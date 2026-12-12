package com.alecdorrington.megalingual.grammar

/** What the languages' regular rules ask of a word's spelling. */
private[grammar] object Spelling:

  /** The vowels of the Latin alphabet, accented or not. */
  private val vowels = "aeiouáéíóúàèìòùâêîôûäëïöüãõœæy".toSet

  /** Whether a letter is a vowel, ignoring case. */
  def vowel(letter: Char): Boolean = vowels(letter.toLower) && letter != 'y'

  /** Whether a word begins with a vowel, ignoring case. */
  def opensWithVowel(word: String): Boolean = word.headOption.exists(vowel)

  /** A word with its last `count` letters replaced by an ending. */
  def ending(word: String, count: Int, suffix: String): String =
    word.dropRight(count) + suffix
