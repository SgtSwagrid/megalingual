package com.alecdorrington.megalingual
package laminar

import com.alecdorrington.megalingual.Slotted.Part
import com.raquo.laminar.api.L.*

extension [A](phrase: Slotted[A])

  /**
    * A phrase's words with an element (or any modifier) standing for each thing
    * it names, where its language puts it: links within a translated sentence.
    * Its [[Slotted.text]] says the same in plain text, for an `aria-label` or a
    * `title`.
    *
    * @param shown
    *   What stands for a thing. It is asked once for each place the phrase
    *   names the thing, so that a thing named twice has two elements, as one
    *   element has only one place in a page.
    *
    * @return
    *   The phrase's words and the things' elements, in order, as an element's
    *   children.
    */
  def children(shown: A => Modifier[HtmlElement]): List[Modifier[HtmlElement]] =
    phrase
      .parts
      .map:
        case Part.Words(words) => words: Modifier[HtmlElement]
        case Part.Thing(thing) => shown(thing)
