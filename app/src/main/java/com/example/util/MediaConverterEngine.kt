package com.example.util

import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.graphics.SurfaceTexture
import android.media.ExifInterface
import android.media.MediaCodec
import android.media.MediaCodecInfo
import android.media.MediaExtractor
import android.media.MediaFormat
import android.media.MediaMuxer
import android.net.Uri
import android.opengl.EGL14
import android.opengl.EGLConfig
import android.opengl.EGLContext
import android.opengl.EGLDisplay
import android.opengl.EGLExt
import android.opengl.EGLSurface
import android.opengl.GLES11Ext
import android.opengl.GLES20
import android.os.Build
import android.os.Environment
import android.os.Handler
import android.os.HandlerThread
import android.provider.MediaStore
import android.view.Surface
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.io.RandomAccessFile
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.FloatBuffer
import java.util.concurrent.TimeUnit
import java.util.concurrent.locks.ReentrantLock
import kotlin.concurrent.withLock

enum class PhotoTargetFormat(val label: String, val ext: String, val mime: String) {
    JPEG("JPEG", "jpg", "image/jpeg"),
    PNG("PNG", "png", "image/png"),
    WEBP("WEBP", "webp", "image/webp")
}

enum class AudioTargetFormat(val label: String, val ext: String, val mime: String) {
    M4A_AAC("M4A (AAC সংকুচিত)", "m4a", "audio/mp4"),
    WAV("WAV (PCM)", "wav", "audio/wav")
}

enum class MediaCategory {
    IMAGE,
    AUDIO,
    VIDEO
}

data class MediaConvertResult(
    val outputFile: File,
    val originalBytes: Long,
    val outputBytes: Long,
    val mimeType: String,
    val displayName: String,
    val category: MediaCategory,
    val summaryNote: String
)

data class VideoUploadOptimizeResult(
    val uriString: String,
    val outputFile: File?,
    val originalBytes: Long,
    val outputBytes: Long,
    val width: Int,
    val height: Int,
    val fps: Int,
    val aspectRatio: Float,
    val wasDownscaledFromAbove480p: Boolean
)

object MediaConverterEngine {

    fun queryUriSizeBytes(context: Context, uri: Uri): Long {
        return try {
            context.contentResolver.openAssetFileDescriptor(uri, "r")?.use { afd ->
                if (afd.length >= 0) afd.length else 0L
            } ?: 0L
        } catch (_: Exception) {
            0L
        }
    }

    fun formatReadableSize(bytes: Long): String {
        if (bytes <= 0L) return "0 KB"
        val kb = bytes / 1024.0
        if (kb < 1024.0) return String.format("%.1f KB", kb)
        val mb = kb / 1024.0
        return String.format("%.2f MB", mb)
    }

    suspend fun convertAndCompressImage(
        context: Context,
        sourceUri: Uri,
        targetFormat: PhotoTargetFormat,
        qualityPercent: Int,
        scalePercent: Int
    ): MediaConvertResult = withContext(Dispatchers.IO) {
        val originalBytes = queryUriSizeBytes(context, sourceUri)
        val boundsOpts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        context.contentResolver.openInputStream(sourceUri)?.use { stream ->
            BitmapFactory.decodeStream(stream, null, boundsOpts)
        }
        val rawW = boundsOpts.outWidth.coerceAtLeast(1)
        val rawH = boundsOpts.outHeight.coerceAtLeast(1)

        var sampleSize = 1
        while ((rawW / sampleSize) > 3000 || (rawH / sampleSize) > 3000) {
            sampleSize *= 2
        }

        val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
        var bitmap = context.contentResolver.openInputStream(sourceUri)?.use { stream ->
            BitmapFactory.decodeStream(stream, null, decodeOpts)
        } ?: throw IllegalStateException("ছবিটি পড়া সম্ভব হয়নি")

        // Apply EXIF rotation when supported
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            try {
                context.contentResolver.openInputStream(sourceUri)?.use { exifStream ->
                    val exif = ExifInterface(exifStream)
                    val orientation = exif.getAttributeInt(
                        ExifInterface.TAG_ORIENTATION,
                        ExifInterface.ORIENTATION_NORMAL
                    )
                    val degrees = when (orientation) {
                        ExifInterface.ORIENTATION_ROTATE_90 -> 90f
                        ExifInterface.ORIENTATION_ROTATE_180 -> 180f
                        ExifInterface.ORIENTATION_ROTATE_270 -> 270f
                        else -> 0f
                    }
                    if (degrees != 0f) {
                        val matrix = Matrix().apply { postRotate(degrees) }
                        val rotated = Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
                        if (rotated != bitmap) bitmap.recycle()
                        bitmap = rotated
                    }
                }
            } catch (_: Exception) {
                // Ignore EXIF read failures
            }
        }

        if (scalePercent in 10..99) {
            val targetW = (bitmap.width * scalePercent / 100f).toInt().coerceAtLeast(16)
            val targetH = (bitmap.height * scalePercent / 100f).toInt().coerceAtLeast(16)
            val scaled = Bitmap.createScaledBitmap(bitmap, targetW, targetH, true)
            if (scaled != bitmap) bitmap.recycle()
            bitmap = scaled
        }

        val outName = "BLicora_IMG_${System.currentTimeMillis()}.${targetFormat.ext}"
        val outFile = File(context.cacheDir, outName)
        val compressFormat = when (targetFormat) {
            PhotoTargetFormat.JPEG -> Bitmap.CompressFormat.JPEG
            PhotoTargetFormat.PNG -> Bitmap.CompressFormat.PNG
            PhotoTargetFormat.WEBP -> if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                Bitmap.CompressFormat.WEBP_LOSSY
            } else {
                @Suppress("DEPRECATION")
                Bitmap.CompressFormat.WEBP
            }
        }

        FileOutputStream(outFile).use { fos ->
            val ok = bitmap.compress(compressFormat, qualityPercent.coerceIn(10, 100), fos)
            if (!ok) throw IllegalStateException("ছবি সংরক্ষণ করা যায়নি")
        }
        val finalW = bitmap.width
        val finalH = bitmap.height
        bitmap.recycle()

        MediaConvertResult(
            outputFile = outFile,
            originalBytes = originalBytes,
            outputBytes = outFile.length(),
            mimeType = targetFormat.mime,
            displayName = outName,
            category = MediaCategory.IMAGE,
            summaryNote = "${targetFormat.label} • ${finalW}×${finalH} px • কোয়ালিটি $qualityPercent%"
        )
    }

    suspend fun convertAndCompressAudio(
        context: Context,
        sourceUri: Uri,
        targetFormat: AudioTargetFormat,
        bitrateBps: Int,
        onProgress: (Float) -> Unit
    ): MediaConvertResult = withContext(Dispatchers.IO) {
        val originalBytes = queryUriSizeBytes(context, sourceUri)
        val extractor = MediaExtractor()
        var decoder: MediaCodec? = null
        var encoder: MediaCodec? = null
        var muxer: MediaMuxer? = null

        val outName = "BLicora_AUD_${System.currentTimeMillis()}.${targetFormat.ext}"
        val outFile = File(context.cacheDir, outName)

        try {
            extractor.setDataSource(context, sourceUri, null)
            var audioTrackIndex = -1
            var inputFormat: MediaFormat? = null
            for (i in 0 until extractor.trackCount) {
                val fmt = extractor.getTrackFormat(i)
                val mime = fmt.getString(MediaFormat.KEY_MIME) ?: ""
                if (mime.startsWith("audio/")) {
                    audioTrackIndex = i
                    inputFormat = fmt
                    break
                }
            }
            if (audioTrackIndex == -1 || inputFormat == null) {
                throw IllegalStateException("ফাইলে কোনো অডিও ট্র্যাক পাওয়া যায়নি")
            }

            extractor.selectTrack(audioTrackIndex)
            val inputMime = inputFormat.getString(MediaFormat.KEY_MIME)!!
            val durationUs = if (inputFormat.containsKey(MediaFormat.KEY_DURATION)) {
                inputFormat.getLong(MediaFormat.KEY_DURATION).coerceAtLeast(1L)
            } else 1L

            var sampleRate = if (inputFormat.containsKey(MediaFormat.KEY_SAMPLE_RATE)) {
                inputFormat.getInteger(MediaFormat.KEY_SAMPLE_RATE)
            } else 44100
            var channelCount = if (inputFormat.containsKey(MediaFormat.KEY_CHANNEL_COUNT)) {
                inputFormat.getInteger(MediaFormat.KEY_CHANNEL_COUNT).coerceIn(1, 2)
            } else 2

            decoder = MediaCodec.createDecoderByType(inputMime)
            decoder.configure(inputFormat, null, null, 0)
            decoder.start()

            if (targetFormat == AudioTargetFormat.WAV) {
                val wavStream = FileOutputStream(outFile)
                // Placeholder 44-byte WAV header
                wavStream.write(ByteArray(44))
                var totalPcmBytes = 0L

                try {
                    val info = MediaCodec.BufferInfo()
                    var inputDone = false
                    var outputDone = false

                    while (!outputDone) {
                        if (!inputDone) {
                            val inIdx = decoder.dequeueInputBuffer(10_000)
                            if (inIdx >= 0) {
                                val inBuf = decoder.getInputBuffer(inIdx)!!
                                val readSize = extractor.readSampleData(inBuf, 0)
                                if (readSize < 0) {
                                    decoder.queueInputBuffer(inIdx, 0, 0, 0, MediaCodec.BUFFER_FLAG_END_OF_STREAM)
                                    inputDone = true
                                } else {
                                    val pts = extractor.sampleTime
                                    decoder.queueInputBuffer(inIdx, 0, readSize, pts, 0)
                                    extractor.advance()
                                    onProgress((pts.toFloat() / durationUs).coerceIn(0f, 0.95f))
                                }
                            }
                        }

                        val outIdx = decoder.dequeueOutputBuffer(info, 10_000)
                        when {
                            outIdx == MediaCodec.INFO_OUTPUT_FORMAT_CHANGED -> {
                                val outFmt = decoder.outputFormat
                                if (outFmt.containsKey(MediaFormat.KEY_SAMPLE_RATE)) {
                                    sampleRate = outFmt.getInteger(MediaFormat.KEY_SAMPLE_RATE)
                                }
                                if (outFmt.containsKey(MediaFormat.KEY_CHANNEL_COUNT)) {
                                    channelCount = outFmt.getInteger(MediaFormat.KEY_CHANNEL_COUNT).coerceIn(1, 2)
                                }
                            }
                            outIdx >= 0 -> {
                                val outBuf = decoder.getOutputBuffer(outIdx)
                                if (outBuf != null && info.size > 0) {
                                    outBuf.position(info.offset)
                                    outBuf.limit(info.offset + info.size)
                                    val chunk = ByteArray(info.size)
                                    outBuf.get(chunk)
                                    wavStream.write(chunk)
                                    totalPcmBytes += chunk.size
                                }
                                decoder.releaseOutputBuffer(outIdx, false)
                                if ((info.flags and MediaCodec.BUFFER_FLAG_END_OF_STREAM) != 0) {
                                    outputDone = true
                                }
                            }
                        }
                    }
                } finally {
                    wavStream.close()
                }
                writeWavHeader(outFile, totalPcmBytes, sampleRate, channelCount, 16)
                onProgress(1f)

                return@withContext MediaConvertResult(
                    outputFile = outFile,
                    originalBytes = originalBytes,
                    outputBytes = outFile.length(),
                    mimeType = targetFormat.mime,
                    displayName = outName,
                    category = MediaCategory.AUDIO,
                    summaryNote = "WAV • $sampleRate Hz • ${if (channelCount == 1) "Mono" else "Stereo"}"
                )
            } else {
                // M4A (AAC) Compressed Output
                val aacMime = "audio/mp4a-latm"
                encoder = MediaCodec.createEncoderByType(aacMime)
                val encFormat = MediaFormat.createAudioFormat(aacMime, sampleRate, channelCount).apply {
                    setInteger(MediaFormat.KEY_AAC_PROFILE, MediaCodecInfo.CodecProfileLevel.AACObjectLC)
                    setInteger(MediaFormat.KEY_BIT_RATE, bitrateBps)
                    setInteger(MediaFormat.KEY_MAX_INPUT_SIZE, 64 * 1024)
                }
                encoder.configure(encFormat, null, null, MediaCodec.CONFIGURE_FLAG_ENCODE)
                encoder.start()

                muxer = MediaMuxer(outFile.absolutePath, MediaMuxer.OutputFormat.MUXER_OUTPUT_MPEG_4)
                var muxerTrackIndex = -1
                var muxerStarted = false

                val decInfo = MediaCodec.BufferInfo()
                val encInfo = MediaCodec.BufferInfo()
                var decInputDone = false
                var decOutputDone = false
                var encOutputDone = false
                var encEosSent = false
                var bytesWrittenPts = 0L

                while (!encOutputDone) {
                    if (!decInputDone) {
                        val inIdx = decoder.dequeueInputBuffer(5_000)
                        if (inIdx >= 0) {
                            val inBuf = decoder.getInputBuffer(inIdx)!!
                            val sampleSize = extractor.readSampleData(inBuf, 0)
                            if (sampleSize < 0) {
                                decoder.queueInputBuffer(inIdx, 0, 0, 0, MediaCodec.BUFFER_FLAG_END_OF_STREAM)
                                decInputDone = true
                            } else {
                                val pts = extractor.sampleTime
                                decoder.queueInputBuffer(inIdx, 0, sampleSize, pts, 0)
                                extractor.advance()
                                onProgress((pts.toFloat() / durationUs).coerceIn(0f, 0.95f))
                            }
                        }
                    }

                    if (!decOutputDone) {
                        val outIdx = decoder.dequeueOutputBuffer(decInfo, 5_000)
                        if (outIdx == MediaCodec.INFO_OUTPUT_FORMAT_CHANGED) {
                            val outFmt = decoder.outputFormat
                            if (outFmt.containsKey(MediaFormat.KEY_SAMPLE_RATE)) {
                                sampleRate = outFmt.getInteger(MediaFormat.KEY_SAMPLE_RATE)
                            }
                            if (outFmt.containsKey(MediaFormat.KEY_CHANNEL_COUNT)) {
                                channelCount = outFmt.getInteger(MediaFormat.KEY_CHANNEL_COUNT).coerceIn(1, 2)
                            }
                        } else if (outIdx >= 0) {
                            val decBuf = decoder.getOutputBuffer(outIdx)
                            if (decBuf != null && decInfo.size > 0) {
                                decBuf.position(decInfo.offset)
                                decBuf.limit(decInfo.offset + decInfo.size)
                                val pcmData = ByteArray(decInfo.size)
                                decBuf.get(pcmData)

                                var offset = 0
                                while (offset < pcmData.size) {
                                    val encInIdx = encoder.dequeueInputBuffer(10_000)
                                    if (encInIdx >= 0) {
                                        val encInBuf = encoder.getInputBuffer(encInIdx)!!
                                        encInBuf.clear()
                                        val chunkLen = minOf(encInBuf.remaining(), pcmData.size - offset)
                                        encInBuf.put(pcmData, offset, chunkLen)
                                        val ptsUs = (bytesWrittenPts * 1_000_000L) / (sampleRate * channelCount * 2L).coerceAtLeast(1L)
                                        encoder.queueInputBuffer(encInIdx, 0, chunkLen, ptsUs, 0)
                                        bytesWrittenPts += chunkLen
                                        offset += chunkLen
                                    } else {
                                        drainAudioEncoder(encoder, encInfo, muxer, { trackIdx ->
                                            muxerTrackIndex = trackIdx
                                            muxerStarted = true
                                        }, { muxerTrackIndex }, { muxerStarted }) {
                                            encOutputDone = true
                                        }
                                    }
                                }
                            }
                            decoder.releaseOutputBuffer(outIdx, false)
                            if ((decInfo.flags and MediaCodec.BUFFER_FLAG_END_OF_STREAM) != 0) {
                                decOutputDone = true
                            }
                        }
                    } else if (!encEosSent) {
                        val encInIdx = encoder.dequeueInputBuffer(10_000)
                        if (encInIdx >= 0) {
                            val ptsUs = (bytesWrittenPts * 1_000_000L) / (sampleRate * channelCount * 2L).coerceAtLeast(1L)
                            encoder.queueInputBuffer(encInIdx, 0, 0, ptsUs, MediaCodec.BUFFER_FLAG_END_OF_STREAM)
                            encEosSent = true
                        }
                    }

                    drainAudioEncoder(encoder, encInfo, muxer, { trackIdx ->
                        muxerTrackIndex = trackIdx
                        muxerStarted = true
                    }, { muxerTrackIndex }, { muxerStarted }) {
                        encOutputDone = true
                    }
                }

                if (muxerStarted) {
                    muxer.stop()
                }
                onProgress(1f)

                return@withContext MediaConvertResult(
                    outputFile = outFile,
                    originalBytes = originalBytes,
                    outputBytes = outFile.length(),
                    mimeType = targetFormat.mime,
                    displayName = outName,
                    category = MediaCategory.AUDIO,
                    summaryNote = "M4A (AAC) • ${bitrateBps / 1000} kbps"
                )
            }
        } finally {
            try { decoder?.stop() } catch (_: Exception) {}
            try { decoder?.release() } catch (_: Exception) {}
            try { encoder?.stop() } catch (_: Exception) {}
            try { encoder?.release() } catch (_: Exception) {}
            try { muxer?.release() } catch (_: Exception) {}
            try { extractor.release() } catch (_: Exception) {}
        }
    }

    private fun drainAudioEncoder(
        encoder: MediaCodec,
        encInfo: MediaCodec.BufferInfo,
        muxer: MediaMuxer,
        onMuxerStarted: (Int) -> Unit,
        getTrackIndex: () -> Int,
        isMuxerStarted: () -> Boolean,
        onEos: () -> Unit
    ) {
        while (true) {
            val outIdx = encoder.dequeueOutputBuffer(encInfo, 2_000)
            when {
                outIdx == MediaCodec.INFO_OUTPUT_FORMAT_CHANGED -> {
                    if (!isMuxerStarted()) {
                        val trackIdx = muxer.addTrack(encoder.outputFormat)
                        muxer.start()
                        onMuxerStarted(trackIdx)
                    }
                }
                outIdx >= 0 -> {
                    val buf = encoder.getOutputBuffer(outIdx)
                    if (buf != null && encInfo.size > 0 && (encInfo.flags and MediaCodec.BUFFER_FLAG_CODEC_CONFIG) == 0 && isMuxerStarted()) {
                        buf.position(encInfo.offset)
                        buf.limit(encInfo.offset + encInfo.size)
                        muxer.writeSampleData(getTrackIndex(), buf, encInfo)
                    }
                    encoder.releaseOutputBuffer(outIdx, false)
                    if ((encInfo.flags and MediaCodec.BUFFER_FLAG_END_OF_STREAM) != 0) {
                        onEos()
                        break
                    }
                }
                else -> break
            }
        }
    }

    suspend fun compressAndReduceVideoFps(
        context: Context,
        sourceUri: Uri,
        targetFps: Int,
        maxShortSidePx: Int,
        targetBitrateBps: Int,
        onProgress: (Float) -> Unit
    ): MediaConvertResult = withContext(Dispatchers.IO) {
        val originalBytes = queryUriSizeBytes(context, sourceUri)
        val extractor = MediaExtractor()
        val audioExtractor = MediaExtractor()
        var decoder: MediaCodec? = null
        var encoder: MediaCodec? = null
        var muxer: MediaMuxer? = null
        var glTranscoder: EglSurfaceTranscoder? = null

        val outName = "BLicora_VID_${System.currentTimeMillis()}.mp4"
        val outFile = File(context.cacheDir, outName)

        try {
            extractor.setDataSource(context, sourceUri, null)
            var videoTrackIndex = -1
            var videoFormat: MediaFormat? = null
            var audioTrackIndex = -1
            var audioFormat: MediaFormat? = null

            for (i in 0 until extractor.trackCount) {
                val fmt = extractor.getTrackFormat(i)
                val mime = fmt.getString(MediaFormat.KEY_MIME) ?: ""
                if (mime.startsWith("video/") && videoTrackIndex == -1) {
                    videoTrackIndex = i
                    videoFormat = fmt
                } else if (mime.startsWith("audio/") && audioTrackIndex == -1) {
                    audioTrackIndex = i
                    audioFormat = fmt
                }
            }

            if (videoTrackIndex == -1 || videoFormat == null) {
                throw IllegalStateException("ভিডিও ফাইলটি পড়া যায়নি")
            }

            val srcWidth = videoFormat.getInteger(MediaFormat.KEY_WIDTH)
            val srcHeight = videoFormat.getInteger(MediaFormat.KEY_HEIGHT)
            val rotation = if (videoFormat.containsKey(MediaFormat.KEY_ROTATION)) {
                videoFormat.getInteger(MediaFormat.KEY_ROTATION)
            } else 0
            val durationUs = if (videoFormat.containsKey(MediaFormat.KEY_DURATION)) {
                videoFormat.getLong(MediaFormat.KEY_DURATION).coerceAtLeast(1L)
            } else 1L

            // Scale preserving aspect ratio while aligning dimensions to multiples of 16
            val shortSide = minOf(srcWidth, srcHeight).coerceAtLeast(1)
            val scale = if (shortSide > maxShortSidePx) maxShortSidePx.toFloat() / shortSide else 1f
            val targetW = (((srcWidth * scale).toInt() / 16) * 16).coerceAtLeast(160)
            val targetH = (((srcHeight * scale).toInt() / 16) * 16).coerceAtLeast(160)

            val videoMime = "video/avc"
            val encFormat = MediaFormat.createVideoFormat(videoMime, targetW, targetH).apply {
                setInteger(MediaFormat.KEY_COLOR_FORMAT, MediaCodecInfo.CodecCapabilities.COLOR_FormatSurface)
                setInteger(MediaFormat.KEY_BIT_RATE, targetBitrateBps)
                setInteger(MediaFormat.KEY_FRAME_RATE, targetFps)
                setInteger(MediaFormat.KEY_I_FRAME_INTERVAL, 2)
            }

            encoder = MediaCodec.createEncoderByType(videoMime)
            encoder.configure(encFormat, null, null, MediaCodec.CONFIGURE_FLAG_ENCODE)
            val encoderInputSurface = encoder.createInputSurface()
            encoder.start()

            glTranscoder = EglSurfaceTranscoder(encoderInputSurface)

            val inputMime = videoFormat.getString(MediaFormat.KEY_MIME)!!
            decoder = MediaCodec.createDecoderByType(inputMime)
            decoder.configure(videoFormat, glTranscoder.decoderSurface, null, 0)
            decoder.start()

            extractor.selectTrack(videoTrackIndex)
            muxer = MediaMuxer(outFile.absolutePath, MediaMuxer.OutputFormat.MUXER_OUTPUT_MPEG_4)
            if (rotation != 0) {
                muxer.setOrientationHint(rotation)
            }

            // Prepare optional audio track passthrough only if compatible (AAC)
            var muxerVideoTrack = -1
            var muxerAudioTrack = -1
            var muxerStarted = false

            val canPassthroughAudio = audioTrackIndex != -1 && audioFormat != null &&
                (audioFormat.getString(MediaFormat.KEY_MIME) == "audio/mp4a-latm" ||
                    audioFormat.getString(MediaFormat.KEY_MIME) == "audio/mpeg")

            val decInfo = MediaCodec.BufferInfo()
            val encInfo = MediaCodec.BufferInfo()
            var decInputDone = false
            var decOutputDone = false
            var encOutputDone = false
            var encEosSignaled = false

            val minFrameDeltaUs = 1_000_000L / targetFps.coerceIn(5, 60)
            var lastRenderedPtsUs = -1L

            while (!encOutputDone) {
                if (!decInputDone) {
                    val inIdx = decoder.dequeueInputBuffer(5_000)
                    if (inIdx >= 0) {
                        val inBuf = decoder.getInputBuffer(inIdx)!!
                        val sampleSize = extractor.readSampleData(inBuf, 0)
                        if (sampleSize < 0) {
                            decoder.queueInputBuffer(inIdx, 0, 0, 0, MediaCodec.BUFFER_FLAG_END_OF_STREAM)
                            decInputDone = true
                        } else {
                            val pts = extractor.sampleTime
                            decoder.queueInputBuffer(inIdx, 0, sampleSize, pts, 0)
                            extractor.advance()
                            onProgress((pts.toFloat() / durationUs * 0.9f).coerceIn(0f, 0.9f))
                        }
                    }
                }

                if (!decOutputDone) {
                    val outIdx = decoder.dequeueOutputBuffer(decInfo, 5_000)
                    if (outIdx >= 0) {
                        val isEos = (decInfo.flags and MediaCodec.BUFFER_FLAG_END_OF_STREAM) != 0
                        val ptsUs = decInfo.presentationTimeUs
                        val shouldKeepFrame = decInfo.size > 0 &&
                            (lastRenderedPtsUs < 0L || (ptsUs - lastRenderedPtsUs) >= minFrameDeltaUs)

                        if (shouldKeepFrame) {
                            decoder.releaseOutputBuffer(outIdx, true)
                            if (glTranscoder.awaitNewImage(1500L)) {
                                glTranscoder.drawFrame(ptsUs)
                                lastRenderedPtsUs = ptsUs
                            }
                        } else {
                            decoder.releaseOutputBuffer(outIdx, false)
                        }

                        if (isEos) {
                            decOutputDone = true
                        }
                    }
                } else if (!encEosSignaled) {
                    encoder.signalEndOfInputStream()
                    encEosSignaled = true
                }

                // Drain encoder
                while (true) {
                    val encOutIdx = encoder.dequeueOutputBuffer(encInfo, 2_000)
                    when {
                        encOutIdx == MediaCodec.INFO_OUTPUT_FORMAT_CHANGED -> {
                            if (!muxerStarted) {
                                muxerVideoTrack = muxer.addTrack(encoder.outputFormat)
                                if (canPassthroughAudio && audioFormat != null) {
                                    try {
                                        muxerAudioTrack = muxer.addTrack(audioFormat)
                                    } catch (_: Exception) {
                                        muxerAudioTrack = -1
                                    }
                                }
                                muxer.start()
                                muxerStarted = true
                            }
                        }
                        encOutIdx >= 0 -> {
                            val encBuf = encoder.getOutputBuffer(encOutIdx)
                            if (encBuf != null && encInfo.size > 0 &&
                                (encInfo.flags and MediaCodec.BUFFER_FLAG_CODEC_CONFIG) == 0 &&
                                muxerStarted
                            ) {
                                encBuf.position(encInfo.offset)
                                encBuf.limit(encInfo.offset + encInfo.size)
                                muxer.writeSampleData(muxerVideoTrack, encBuf, encInfo)
                            }
                            encoder.releaseOutputBuffer(encOutIdx, false)
                            if ((encInfo.flags and MediaCodec.BUFFER_FLAG_END_OF_STREAM) != 0) {
                                encOutputDone = true
                                break
                            }
                        }
                        else -> break
                    }
                }
            }

            // Copy audio track samples if compatible and muxer started
            if (muxerStarted && muxerAudioTrack != -1) {
                audioExtractor.setDataSource(context, sourceUri, null)
                audioExtractor.selectTrack(audioTrackIndex)
                val maxAudioBuf = if (audioFormat!!.containsKey(MediaFormat.KEY_MAX_INPUT_SIZE)) {
                    audioFormat.getInteger(MediaFormat.KEY_MAX_INPUT_SIZE).coerceAtLeast(64 * 1024)
                } else 256 * 1024
                val audioBuf = ByteBuffer.allocateDirect(maxAudioBuf)
                val audioInfo = MediaCodec.BufferInfo()

                while (true) {
                    audioBuf.clear()
                    val size = audioExtractor.readSampleData(audioBuf, 0)
                    if (size < 0) break
                    audioInfo.offset = 0
                    audioInfo.size = size
                    audioInfo.presentationTimeUs = audioExtractor.sampleTime
                    audioInfo.flags = if ((audioExtractor.sampleFlags and MediaExtractor.SAMPLE_FLAG_SYNC) != 0) {
                        MediaCodec.BUFFER_FLAG_KEY_FRAME
                    } else 0
                    muxer.writeSampleData(muxerAudioTrack, audioBuf, audioInfo)
                    audioExtractor.advance()
                }
            }

            if (muxerStarted) {
                muxer.stop()
            }
            onProgress(1f)

            return@withContext MediaConvertResult(
                outputFile = outFile,
                originalBytes = originalBytes,
                outputBytes = outFile.length(),
                mimeType = "video/mp4",
                displayName = outName,
                category = MediaCategory.VIDEO,
                summaryNote = "MP4 • ${targetW}×${targetH} • $targetFps FPS • ${targetBitrateBps / 1000} kbps"
            )
        } finally {
            try { decoder?.stop() } catch (_: Exception) {}
            try { decoder?.release() } catch (_: Exception) {}
            try { encoder?.stop() } catch (_: Exception) {}
            try { encoder?.release() } catch (_: Exception) {}
            try { glTranscoder?.release() } catch (_: Exception) {}
            try { muxer?.release() } catch (_: Exception) {}
            try { extractor.release() } catch (_: Exception) {}
            try { audioExtractor.release() } catch (_: Exception) {}
        }
    }

    suspend fun optimizeVideoForUpload(
        context: Context,
        sourceUri: Uri,
        maxSizeMb: Int = 50,
        onProgress: (Float) -> Unit
    ): VideoUploadOptimizeResult = withContext(Dispatchers.IO) {
        val originalBytes = queryUriSizeBytes(context, sourceUri)
        val extractor = MediaExtractor()
        var srcWidth = 640
        var srcHeight = 480
        var rotation = 0
        var durationUs = 1_000_000L

        try {
            extractor.setDataSource(context, sourceUri, null)
            for (i in 0 until extractor.trackCount) {
                val fmt = extractor.getTrackFormat(i)
                val mime = fmt.getString(MediaFormat.KEY_MIME) ?: ""
                if (mime.startsWith("video/")) {
                    srcWidth = fmt.getInteger(MediaFormat.KEY_WIDTH)
                    srcHeight = fmt.getInteger(MediaFormat.KEY_HEIGHT)
                    if (fmt.containsKey(MediaFormat.KEY_ROTATION)) {
                        rotation = fmt.getInteger(MediaFormat.KEY_ROTATION)
                    }
                    if (fmt.containsKey(MediaFormat.KEY_DURATION)) {
                        durationUs = fmt.getLong(MediaFormat.KEY_DURATION).coerceAtLeast(1L)
                    }
                    break
                }
            }
        } finally {
            try { extractor.release() } catch (_: Exception) {}
        }

        val dispW = if (rotation == 90 || rotation == 270) srcHeight else srcWidth
        val dispH = if (rotation == 90 || rotation == 270) srcWidth else srcHeight
        val aspectRatio = (dispW.toFloat() / dispH.toFloat().coerceAtLeast(1f)).coerceIn(9f / 16f, 16f / 9f)

        val shortSide = minOf(srcWidth, srcHeight).coerceAtLeast(1)
        val isAbove480p = shortSide > 480
        val maxShortSide = if (isAbove480p) 480 else shortSide

        val scale = if (shortSide > maxShortSide) maxShortSide.toFloat() / shortSide else 1f
        val outW = (((srcWidth * scale).toInt() / 16) * 16).coerceAtLeast(160)
        val outH = (((srcHeight * scale).toInt() / 16) * 16).coerceAtLeast(160)

        // Adaptive bitrate so even long videos stay safely below 50 MB without trimming/cutting
        val durationSec = (durationUs / 1_000_000.0).coerceAtLeast(1.0)
        val maxTotalBps = ((maxSizeMb * 1024L * 1024L * 8L * 0.88) / durationSec).toInt()
        val targetBitrateBps = minOf(950_000, maxOf(350_000, maxTotalBps - 128_000))

        val maxAllowedBytes = maxSizeMb * 1024L * 1024L

        return@withContext try {
            val result = compressAndReduceVideoFps(
                context = context,
                sourceUri = sourceUri,
                targetFps = 24,
                maxShortSidePx = maxShortSide,
                targetBitrateBps = targetBitrateBps,
                onProgress = onProgress
            )
            if (result.outputBytes > maxAllowedBytes) {
                throw IllegalStateException("ভিডিও সাইজ ৫০ MB-এর বেশি হয়ে যাচ্ছে")
            }
            VideoUploadOptimizeResult(
                uriString = Uri.fromFile(result.outputFile).toString(),
                outputFile = result.outputFile,
                originalBytes = originalBytes,
                outputBytes = result.outputBytes,
                width = if (rotation == 90 || rotation == 270) outH else outW,
                height = if (rotation == 90 || rotation == 270) outW else outH,
                fps = 24,
                aspectRatio = aspectRatio,
                wasDownscaledFromAbove480p = isAbove480p
            )
        } catch (e: Exception) {
            if (originalBytes in 1L..maxAllowedBytes) {
                onProgress(1f)
                VideoUploadOptimizeResult(
                    uriString = sourceUri.toString(),
                    outputFile = null,
                    originalBytes = originalBytes,
                    outputBytes = originalBytes,
                    width = dispW,
                    height = dispH,
                    fps = 24,
                    aspectRatio = aspectRatio,
                    wasDownscaledFromAbove480p = false
                )
            } else {
                throw e
            }
        }
    }

    suspend fun saveResultToMediaStoreQPlus(
        context: Context,
        result: MediaConvertResult
    ): Boolean = withContext(Dispatchers.IO) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) return@withContext false
        val resolver = context.contentResolver
        val (collection, relativePath) = when (result.category) {
            MediaCategory.IMAGE -> Pair(
                MediaStore.Images.Media.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY),
                "${Environment.DIRECTORY_PICTURES}/BLicora"
            )
            MediaCategory.AUDIO -> Pair(
                MediaStore.Audio.Media.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY),
                "${Environment.DIRECTORY_MUSIC}/BLicora"
            )
            MediaCategory.VIDEO -> Pair(
                MediaStore.Video.Media.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY),
                "${Environment.DIRECTORY_MOVIES}/BLicora"
            )
        }

        val values = ContentValues().apply {
            put(MediaStore.MediaColumns.DISPLAY_NAME, result.displayName)
            put(MediaStore.MediaColumns.MIME_TYPE, result.mimeType)
            put(MediaStore.MediaColumns.RELATIVE_PATH, relativePath)
            put(MediaStore.MediaColumns.IS_PENDING, 1)
        }

        val itemUri = resolver.insert(collection, values) ?: return@withContext false
        return@withContext try {
            resolver.openOutputStream(itemUri)?.use { out ->
                FileInputStream(result.outputFile).use { input ->
                    input.copyTo(out)
                }
            }
            values.clear()
            values.put(MediaStore.MediaColumns.IS_PENDING, 0)
            resolver.update(itemUri, values, null, null)
            true
        } catch (_: Exception) {
            resolver.delete(itemUri, null, null)
            false
        }
    }

    suspend fun writeFileToUri(context: Context, sourceFile: File, destUri: Uri): Boolean =
        withContext(Dispatchers.IO) {
            try {
                context.contentResolver.openOutputStream(destUri)?.use { out ->
                    FileInputStream(sourceFile).use { input ->
                        input.copyTo(out)
                    }
                }
                true
            } catch (_: Exception) {
                false
            }
        }

    private fun writeWavHeader(
        wavFile: File,
        totalAudioLen: Long,
        sampleRate: Int,
        channels: Int,
        bitsPerSample: Int
    ) {
        val byteRate = sampleRate * channels * bitsPerSample / 8L
        val totalDataLen = totalAudioLen + 36L
        val header = ByteArray(44)
        header[0] = 'R'.code.toByte()
        header[1] = 'I'.code.toByte()
        header[2] = 'F'.code.toByte()
        header[3] = 'F'.code.toByte()
        header[4] = (totalDataLen and 0xff).toByte()
        header[5] = ((totalDataLen shr 8) and 0xff).toByte()
        header[6] = ((totalDataLen shr 16) and 0xff).toByte()
        header[7] = ((totalDataLen shr 24) and 0xff).toByte()
        header[8] = 'W'.code.toByte()
        header[9] = 'A'.code.toByte()
        header[10] = 'V'.code.toByte()
        header[11] = 'E'.code.toByte()
        header[12] = 'f'.code.toByte()
        header[13] = 'm'.code.toByte()
        header[14] = 't'.code.toByte()
        header[15] = ' '.code.toByte()
        header[16] = 16
        header[17] = 0
        header[18] = 0
        header[19] = 0
        header[20] = 1
        header[21] = 0
        header[22] = channels.toByte()
        header[23] = 0
        header[24] = (sampleRate and 0xff).toByte()
        header[25] = ((sampleRate shr 8) and 0xff).toByte()
        header[26] = ((sampleRate shr 16) and 0xff).toByte()
        header[27] = ((sampleRate shr 24) and 0xff).toByte()
        header[28] = (byteRate and 0xff).toByte()
        header[29] = ((byteRate shr 8) and 0xff).toByte()
        header[30] = ((byteRate shr 16) and 0xff).toByte()
        header[31] = ((byteRate shr 24) and 0xff).toByte()
        header[32] = (channels * bitsPerSample / 8).toByte()
        header[33] = 0
        header[34] = bitsPerSample.toByte()
        header[35] = 0
        header[36] = 'd'.code.toByte()
        header[37] = 'a'.code.toByte()
        header[38] = 't'.code.toByte()
        header[39] = 'a'.code.toByte()
        header[40] = (totalAudioLen and 0xff).toByte()
        header[41] = ((totalAudioLen shr 8) and 0xff).toByte()
        header[42] = ((totalAudioLen shr 16) and 0xff).toByte()
        header[43] = ((totalAudioLen shr 24) and 0xff).toByte()

        RandomAccessFile(wavFile, "rw").use { raf ->
            raf.seek(0)
            raf.write(header)
        }
    }
}

private class EglSurfaceTranscoder(encoderInputSurface: Surface) {
    private var eglDisplay: EGLDisplay = EGL14.EGL_NO_DISPLAY
    private var eglContext: EGLContext = EGL14.EGL_NO_CONTEXT
    private var eglSurface: EGLSurface = EGL14.EGL_NO_SURFACE
    private val frameThread = HandlerThread("BlicoraVideoFrameThread").apply { start() }
    private val frameLock = ReentrantLock()
    private val frameCondition = frameLock.newCondition()
    private var frameAvailable = false

    private var textureId = 0
    private var surfaceTexture: SurfaceTexture
    val decoderSurface: Surface

    private var program = 0
    private var maPositionHandle = 0
    private var maTextureHandle = 0
    private var muMVPMatrixHandle = 0
    private var muSTMatrixHandle = 0

    private val mvpMatrix = FloatArray(16)
    private val stMatrix = FloatArray(16)
    private val triangleVertices: FloatBuffer

    init {
        eglDisplay = EGL14.eglGetDisplay(EGL14.EGL_DEFAULT_DISPLAY)
        val version = IntArray(2)
        EGL14.eglInitialize(eglDisplay, version, 0, version, 1)

        val attribList = intArrayOf(
            EGL14.EGL_RED_SIZE, 8,
            EGL14.EGL_GREEN_SIZE, 8,
            EGL14.EGL_BLUE_SIZE, 8,
            EGL14.EGL_ALPHA_SIZE, 8,
            EGL14.EGL_RENDERABLE_TYPE, EGL14.EGL_OPENGL_ES2_BIT,
            0x3142, 1, // EGL_RECORDABLE_ANDROID
            EGL14.EGL_NONE
        )
        val configs = arrayOfNulls<EGLConfig>(1)
        val numConfigs = IntArray(1)
        EGL14.eglChooseConfig(eglDisplay, attribList, 0, configs, 0, configs.size, numConfigs, 0)

        val contextAttribs = intArrayOf(EGL14.EGL_CONTEXT_CLIENT_VERSION, 2, EGL14.EGL_NONE)
        eglContext = EGL14.eglCreateContext(eglDisplay, configs[0], EGL14.EGL_NO_CONTEXT, contextAttribs, 0)

        val surfaceAttribs = intArrayOf(EGL14.EGL_NONE)
        eglSurface = EGL14.eglCreateWindowSurface(eglDisplay, configs[0], encoderInputSurface, surfaceAttribs, 0)
        EGL14.eglMakeCurrent(eglDisplay, eglSurface, eglSurface, eglContext)

        val coords = floatArrayOf(
            -1f, -1f, 0f, 0f, 0f,
            1f, -1f, 0f, 1f, 0f,
            -1f, 1f, 0f, 0f, 1f,
            1f, 1f, 0f, 1f, 1f
        )
        triangleVertices = ByteBuffer.allocateDirect(coords.size * 4)
            .order(ByteOrder.nativeOrder())
            .asFloatBuffer()
            .apply {
                put(coords)
                position(0)
            }

        initGlProgram()

        val textures = IntArray(1)
        GLES20.glGenTextures(1, textures, 0)
        textureId = textures[0]
        GLES20.glBindTexture(GLES11Ext.GL_TEXTURE_EXTERNAL_OES, textureId)
        GLES20.glTexParameterf(GLES11Ext.GL_TEXTURE_EXTERNAL_OES, GLES20.GL_TEXTURE_MIN_FILTER, GLES20.GL_LINEAR.toFloat())
        GLES20.glTexParameterf(GLES11Ext.GL_TEXTURE_EXTERNAL_OES, GLES20.GL_TEXTURE_MAG_FILTER, GLES20.GL_LINEAR.toFloat())
        GLES20.glTexParameteri(GLES11Ext.GL_TEXTURE_EXTERNAL_OES, GLES20.GL_TEXTURE_WRAP_S, GLES20.GL_CLAMP_TO_EDGE)
        GLES20.glTexParameteri(GLES11Ext.GL_TEXTURE_EXTERNAL_OES, GLES20.GL_TEXTURE_WRAP_T, GLES20.GL_CLAMP_TO_EDGE)

        surfaceTexture = SurfaceTexture(textureId)
        surfaceTexture.setOnFrameAvailableListener({
            frameLock.withLock {
                frameAvailable = true
                frameCondition.signalAll()
            }
        }, Handler(frameThread.looper))
        decoderSurface = Surface(surfaceTexture)
    }

    fun awaitNewImage(timeoutMs: Long): Boolean {
        frameLock.withLock {
            val deadline = System.nanoTime() + TimeUnit.MILLISECONDS.toNanos(timeoutMs)
            while (!frameAvailable) {
                val remaining = deadline - System.nanoTime()
                if (remaining <= 0L) return false
                frameCondition.await(remaining, TimeUnit.NANOSECONDS)
            }
            frameAvailable = false
        }
        surfaceTexture.updateTexImage()
        return true
    }

    fun drawFrame(ptsUs: Long) {
        surfaceTexture.getTransformMatrix(stMatrix)
        android.opengl.Matrix.setIdentityM(mvpMatrix, 0)

        GLES20.glClearColor(0f, 0f, 0f, 1f)
        GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT)
        GLES20.glUseProgram(program)

        GLES20.glActiveTexture(GLES20.GL_TEXTURE0)
        GLES20.glBindTexture(GLES11Ext.GL_TEXTURE_EXTERNAL_OES, textureId)

        triangleVertices.position(0)
        GLES20.glVertexAttribPointer(maPositionHandle, 3, GLES20.GL_FLOAT, false, 20, triangleVertices)
        GLES20.glEnableVertexAttribArray(maPositionHandle)

        triangleVertices.position(3)
        GLES20.glVertexAttribPointer(maTextureHandle, 2, GLES20.GL_FLOAT, false, 20, triangleVertices)
        GLES20.glEnableVertexAttribArray(maTextureHandle)

        GLES20.glUniformMatrix4fv(muMVPMatrixHandle, 1, false, mvpMatrix, 0)
        GLES20.glUniformMatrix4fv(muSTMatrixHandle, 1, false, stMatrix, 0)

        GLES20.glDrawArrays(GLES20.GL_TRIANGLE_STRIP, 0, 4)

        EGLExt.eglPresentationTimeANDROID(eglDisplay, eglSurface, ptsUs * 1000L)
        EGL14.eglSwapBuffers(eglDisplay, eglSurface)
    }

    fun release() {
        try { decoderSurface.release() } catch (_: Exception) {}
        try { surfaceTexture.release() } catch (_: Exception) {}
        try { frameThread.quitSafely() } catch (_: Exception) {}
        if (eglDisplay !== EGL14.EGL_NO_DISPLAY) {
            EGL14.eglMakeCurrent(eglDisplay, EGL14.EGL_NO_SURFACE, EGL14.EGL_NO_SURFACE, EGL14.EGL_NO_CONTEXT)
            if (eglSurface !== EGL14.EGL_NO_SURFACE) EGL14.eglDestroySurface(eglDisplay, eglSurface)
            if (eglContext !== EGL14.EGL_NO_CONTEXT) EGL14.eglDestroyContext(eglDisplay, eglContext)
            EGL14.eglReleaseThread()
            EGL14.eglTerminate(eglDisplay)
        }
        eglDisplay = EGL14.EGL_NO_DISPLAY
        eglContext = EGL14.EGL_NO_CONTEXT
        eglSurface = EGL14.EGL_NO_SURFACE
    }

    private fun initGlProgram() {
        val vertexShaderCode = """
            uniform mat4 uMVPMatrix;
            uniform mat4 uSTMatrix;
            attribute vec4 aPosition;
            attribute vec4 aTextureCoord;
            varying vec2 vTextureCoord;
            void main() {
                gl_Position = uMVPMatrix * aPosition;
                vTextureCoord = (uSTMatrix * aTextureCoord).xy;
            }
        """.trimIndent()

        val fragmentShaderCode = """
            #extension GL_OES_EGL_image_external : require
            precision mediump float;
            varying vec2 vTextureCoord;
            uniform samplerExternalOES sTexture;
            void main() {
                gl_FragColor = texture2D(sTexture, vTextureCoord);
            }
        """.trimIndent()

        val vShader = loadShader(GLES20.GL_VERTEX_SHADER, vertexShaderCode)
        val fShader = loadShader(GLES20.GL_FRAGMENT_SHADER, fragmentShaderCode)
        program = GLES20.glCreateProgram()
        GLES20.glAttachShader(program, vShader)
        GLES20.glAttachShader(program, fShader)
        GLES20.glLinkProgram(program)

        maPositionHandle = GLES20.glGetAttribLocation(program, "aPosition")
        maTextureHandle = GLES20.glGetAttribLocation(program, "aTextureCoord")
        muMVPMatrixHandle = GLES20.glGetUniformLocation(program, "uMVPMatrix")
        muSTMatrixHandle = GLES20.glGetUniformLocation(program, "uSTMatrix")
    }

    private fun loadShader(type: Int, code: String): Int {
        val shader = GLES20.glCreateShader(type)
        GLES20.glShaderSource(shader, code)
        GLES20.glCompileShader(shader)
        return shader
    }
}
