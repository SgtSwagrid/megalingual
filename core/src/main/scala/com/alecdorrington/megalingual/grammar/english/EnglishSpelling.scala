package com.alecdorrington.megalingual.grammar.english

import com.alecdorrington.megalingual.grammar.Spelling.vowel

/** What English's regular rules ask of a word's spelling. */
private[english] object EnglishSpelling:

  /** Whether a word ends in a consonant and then `y`, as `try` does. */
  def endsInConsonantY(word: String): Boolean = word.length > 1 &&
    word.last == 'y' && !vowel(word(word.length - 2))

  /** The word's last letter, written again. */
  def doubled(word: String): String = word + word.last
