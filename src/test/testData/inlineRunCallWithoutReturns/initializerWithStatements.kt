fun compute(): Int {
    val result = <caret>run {
        val first = 1
        first + 1
    }
    return result
}
