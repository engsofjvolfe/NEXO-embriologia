package org.nexo.motor.core.content

fun retentionPeriodText(retentionPeriod: String): String {
    val parts = listOfNotNull(
        YEARS.find(retentionPeriod)?.groupValues?.get(1)?.toInt()?.let { pluralized(it, "ano", "anos") },
        MONTHS.find(retentionPeriod)?.groupValues?.get(1)?.toInt()?.let { pluralized(it, "mês", "meses") },
        DAYS.find(retentionPeriod)?.groupValues?.get(1)?.toInt()?.let { pluralized(it, "dia", "dias") },
    )
    return joinedWithAnd(parts)
}

private val YEARS = Regex("(\\d+)Y")
private val MONTHS = Regex("(\\d+)M")
private val DAYS = Regex("(\\d+)D")

private fun pluralized(quantity: Int, singular: String, plural: String): String =
    "$quantity ${if (quantity == 1) singular else plural}"

private fun joinedWithAnd(parts: List<String>): String = when (parts.size) {
    0 -> ""
    1 -> parts[0]
    else -> parts.dropLast(1).joinToString(", ") + " e " + parts.last()
}
