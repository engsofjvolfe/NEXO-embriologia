package org.nexo.motor.core.content

import kotlin.test.Test
import kotlin.test.assertEquals

class RetentionPeriodTest {

    @Test
    fun `retentionPeriodText no singular de mes`() {
        assertEquals("1 mês", retentionPeriodText("P1M"))
    }

    @Test
    fun `retentionPeriodText no plural de mes`() {
        assertEquals("6 meses", retentionPeriodText("P6M"))
    }

    @Test
    fun `retentionPeriodText no singular de ano`() {
        assertEquals("1 ano", retentionPeriodText("P1Y"))
    }

    @Test
    fun `retentionPeriodText no plural de ano`() {
        assertEquals("2 anos", retentionPeriodText("P2Y"))
    }

    @Test
    fun `retentionPeriodText no singular de dia`() {
        assertEquals("1 dia", retentionPeriodText("P1D"))
    }

    @Test
    fun `retentionPeriodText no plural de dia`() {
        assertEquals("10 dias", retentionPeriodText("P10D"))
    }

    @Test
    fun `retentionPeriodText junta dois componentes com e`() {
        assertEquals("1 ano e 6 meses", retentionPeriodText("P1Y6M"))
    }

    @Test
    fun `retentionPeriodText junta tres componentes com virgula e e`() {
        assertEquals("2 anos, 3 meses e 10 dias", retentionPeriodText("P2Y3M10D"))
    }
}
