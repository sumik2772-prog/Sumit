package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.util.QrCodeGenerator
import com.example.util.UpiHelper
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

  @Test
  fun `read string from context`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertEquals("SRGO", appName)
  }

  @Test
  fun `upi and table deep links are well formed`() {
    val upi = UpiHelper.buildUpiDeepLink(
      upiId = "9572873396-2@axl",
      payeeName = "Sumit Kumar Prasad",
      amount = 499,
      note = "SRGO Monthly"
    )
    assertTrue(upi.startsWith("upi://pay?"))
    assertTrue(upi.contains("am=499"))

    val tableLink = UpiHelper.buildTableLink("Table 3")
    assertEquals("srgo://menu?table=Table%203", tableLink)
  }

  @Test
  fun `offline qr generator produces bitmap`() = runTest {
    val bmp = QrCodeGenerator.generateQrBitmap("srgo://menu?table=Table%201", sizePx = 256)
    assertNotNull(bmp)
    assertEquals(256, bmp!!.width)
    assertEquals(256, bmp.height)
  }
}
