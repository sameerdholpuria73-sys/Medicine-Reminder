package com.example

import com.example.data.model.DoseStatus
import com.example.data.model.Medicine
import org.junit.Assert.assertEquals
import org.junit.Test

class ExampleUnitTest {
  @Test
  fun addition_isCorrect() {
    assertEquals(4, 2 + 2)
  }

  @Test
  fun testMedicineEntityCreation() {
    val medicine = Medicine(
      id = 1L,
      name = "Paracetamol",
      dosage = "500mg",
      instructions = "After Food",
      scheduledTime = "08:00 AM",
      timeSlot = "MORNING",
      todayStatus = DoseStatus.PENDING
    )

    assertEquals("Paracetamol", medicine.name)
    assertEquals("500mg", medicine.dosage)
    assertEquals("08:00 AM", medicine.scheduledTime)
    assertEquals(DoseStatus.PENDING, medicine.todayStatus)
  }
}

