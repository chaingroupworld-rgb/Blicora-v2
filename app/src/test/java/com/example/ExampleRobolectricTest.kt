package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.model.BtebGrade
import com.example.data.model.BtebProbidhan
import com.example.data.repository.PolytechnicDirectory
import com.example.data.repository.SyllabusData
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class ExampleRobolectricTest {

  @Test
  fun `read string from context`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertEquals("BLicora", appName)
  }

  @Test
  fun `verify syllabus data has four technologies`() {
    assertEquals(4, SyllabusData.technologies.size)
    val cmtSyllabus = SyllabusData.getSyllabusForTech("cmt")
    assertEquals(8, cmtSyllabus.size)
    assertTrue(cmtSyllabus[0].subjects.isNotEmpty())
  }

  @Test
  fun `verify polytechnic directory has 179 institutes`() {
    assertEquals(179, PolytechnicDirectory.institutes.size)
    val govt = PolytechnicDirectory.getInstitutesByType(isGovernment = true)
    val privateList = PolytechnicDirectory.getInstitutesByType(isGovernment = false)
    assertEquals(179, govt.size + privateList.size)
    assertTrue(govt.all { it.type == "Government" })
    assertTrue(privateList.all { it.type == "Private" })
  }

  @Test
  fun `verify department categories exist`() {
    assertTrue(PolytechnicDirectory.departmentCategories.isNotEmpty())
    val coreCategory = PolytechnicDirectory.departmentCategories.find {
      it.categoryNameBn.contains("Core Technologies")
    }
    assertTrue(coreCategory != null && coreCategory.departments.isNotEmpty())
  }

  @Test
  fun `verify bteb grade point values`() {
    assertEquals(4.00, BtebGrade.A_PLUS.point, 0.001)
    assertEquals(3.75, BtebGrade.A.point, 0.001)
    assertEquals(0.00, BtebGrade.F.point, 0.001)
  }

  @Test
  fun `verify bteb 2022 probidhan weightage sum is 100 percent`() {
    val sum = BtebProbidhan.PROBIDHAN_2022.weightages.sum()
    assertEquals(1.0, sum, 0.001)
  }
}
