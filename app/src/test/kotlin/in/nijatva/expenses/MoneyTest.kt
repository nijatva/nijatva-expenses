package `in`.nijatva.expenses

import `in`.nijatva.expenses.data.Expense
import `in`.nijatva.expenses.ui.toPaise
import org.junit.Assert.assertEquals
import org.junit.Test

/** Money is stored in paise, so these are the tests that keep a total honest. */
class MoneyTest {

    @Test
    fun `whole rupees`() = assertEquals(1200L, toPaise("12"))

    @Test
    fun `one decimal is ten paise`() = assertEquals(1250L, toPaise("12.5"))

    @Test
    fun `two decimals`() = assertEquals(1299L, toPaise("12.99"))

    @Test
    fun `more than two decimals is cut, not rounded up`() = assertEquals(1299L, toPaise("12.999"))

    @Test
    fun `a leading dot is allowed`() = assertEquals(50L, toPaise(".5"))

    @Test
    fun `empty is zero`() = assertEquals(0L, toPaise(""))

    @Test
    fun `a bare dot is zero`() = assertEquals(0L, toPaise("."))

    @Test
    fun `text is zero rather than a crash`() = assertEquals(0L, toPaise("abc"))

    @Test
    fun `a thousand rupees formats with a comma`() =
        assertEquals("₹1,000.00", Expense(0, 100_000L, "Food").rupees())

    @Test
    fun `paise under a rupee keeps the leading zero`() =
        assertEquals("₹0.05", Expense(0, 5L, "Food").rupees())

    @Test
    fun `a total of many small amounts is exact`() {
        val total = (1..10).sumOf { 10L }
        assertEquals(100L, total)
        assertEquals("₹1.00", Expense(0, total, "Food").rupees())
    }
}
