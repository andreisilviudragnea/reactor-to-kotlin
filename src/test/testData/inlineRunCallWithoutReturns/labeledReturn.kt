fun compute(flag: Boolean): Int {
    val result = <caret>run {
        if (flag) return@run 0
        1
    }
    return result
}
