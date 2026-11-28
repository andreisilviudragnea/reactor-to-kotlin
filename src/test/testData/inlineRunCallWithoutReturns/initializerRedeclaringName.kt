fun compute(): Int {
    val first = 2
    val result = <caret>run {
        val first = 1
        first + 1
    }
    return result + first
}
