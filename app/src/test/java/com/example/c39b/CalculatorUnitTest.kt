package com.example.c39b

import junit.framework.TestCase.assertEquals
import org.junit.Test

class CalculatorUnitTest {
    @Test
    fun addTest(){
        //GIVEN
        val calculator = Calculator()
        //WHEN
        val result = calculator.add(2,3)
        //THEN
        assertEquals(5,result)
    }
}
