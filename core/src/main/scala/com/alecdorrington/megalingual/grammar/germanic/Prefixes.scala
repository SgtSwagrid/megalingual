package com.alecdorrington.megalingual.grammar.germanic

import com.alecdorrington.megalingual.grammar.Spelling

/** How German and Dutch verbs are told to begin with a prefix. */
private[grammar] object Prefixes:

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
  private def onset(word: String): Boolean = word
    .headOption
    .exists(Spelling.vowel) || word.lift(1).exists(Spelling.vowel) ||
    onsets.exists(word.startsWith)

  /**
    * Whether a verb begins with one of the prefixes, the rest of it beginning
    * as a word may (so not `bellen`, `ernten`).
    */
  def prefixed(verb: String, prefixes: List[String]): Boolean = prefixes.exists(
    prefix => verb.startsWith(prefix) && onset(verb.drop(prefix.length)),
  )
