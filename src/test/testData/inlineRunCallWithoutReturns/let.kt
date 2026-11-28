fun compute(): Int {
    val result = 1.<caret>let { it + 1 }
    return result
}
