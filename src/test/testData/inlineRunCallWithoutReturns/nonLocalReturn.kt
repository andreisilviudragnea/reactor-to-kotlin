fun compute(flag: Boolean): Int {
    val result = <caret>run {
        if (flag) return 0
        1
    }
    return result
}
