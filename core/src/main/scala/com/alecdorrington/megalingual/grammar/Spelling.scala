package com.alecdorrington.megalingual.grammar

/** What the languages' regular rules ask of a word's spelling. */
private[grammar] object Spelling:

  /** The vowels of the Latin alphabet, accented or not. */
  private val vowels = "aeiouáéíóúàèìòùâêîôûäëïöüãõœæy".toSet

  /** Whether a letter is a vowel, ignoring case. */
  def vowel(letter: Char): Boolean = vowels(letter.toLower) && letter != 'y'

  /** Whether a word begins with a vowel, ignoring case. */
  def opensWithVowel(word: String): Boolean = word.headOption.exists(vowel)

  /** Whether a word ends in a consonant and then `y`, as `try` does. */
  def endsInConsonantY(word: String): Boolean = word.length > 1 &&
    word.last == 'y' && !vowel(word(word.length - 2))

  /** A word with its last `count` letters replaced by an ending. */
  def ending(word: String, count: Int, suffix: String): String =
    word.dropRight(count) + suffix

  /** The word's last letter, written again. */
  def doubled(word: String): String = word + word.last

  /** The clusters of consonants a German or Dutch word may begin with. */
  private val onsets = List(
    "schr",
    "schl",
    "schw",
    "spr",
    "str",
    "sch",
    "ch",
    "st",
    "sp",
    "pf",
    "tr",
    "br",
    "pr",
    "kl",
    "gl",
    "bl",
    "fl",
    "fr",
    "gr",
    "kr",
    "dr",
    "zw",
    "kn",
    "gn",
    "wr",
    "sl",
    "sm",
    "sn",
    "sw",
  )

  /**
    * Whether a word may begin with these letters: a vowel, a consonant before a
    * vowel, or a cluster of consonants words begin with.
    */
  def onset(word: String): Boolean = word.headOption.exists(vowel) ||
    word.lift(1).exists(vowel) || onsets.exists(word.startsWith)

  /**
    * Whether a verb begins with one of the prefixes, the rest of it beginning
    * as a word may (so not `bellen`, `ernten`).
    */
  def prefixed(verb: String, prefixes: List[String]): Boolean = prefixes.exists(
    prefix => verb.startsWith(prefix) && onset(verb.drop(prefix.length)),
  )
