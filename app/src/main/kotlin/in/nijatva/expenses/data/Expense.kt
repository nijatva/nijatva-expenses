package `in`.nijatva.expenses.data

/**
 * One spend. Amounts are stored in **paise** (integer), not rupees as a Double: 0.1 + 0.2 in
 * floating point is 0.30000000000000004, and a money app that is off by a paisa is a broken app.
 */
data class Expense(
    val id: Long,
    val paise: Long,
    val category: String,
    val note: String = "",
    val at: Long = System.currentTimeMillis(),
) {
    fun rupees(): String {
        val whole = paise / 100
        val fraction = (paise % 100).toInt()
        return "₹%,d.%02d".format(whole, fraction)
    }
}
