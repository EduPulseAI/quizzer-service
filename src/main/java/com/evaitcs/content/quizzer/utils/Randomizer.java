package com.evaitcs.content.quizzer.utils;

import java.util.*;

public class Randomizer {

  public static Set<Long> randomize(Collection<Long> values, int maxSize) {
    Set<Long> selected = new HashSet<>(maxSize);
    List<Long> shuffled = new ArrayList<>(values);
    Collections.shuffle(shuffled);

    int count = Math.min(maxSize, shuffled.size());
    Iterator<Long> iterator =  shuffled.iterator();

    while (iterator.hasNext() && count-- > 0) {
      long next = iterator.next();
      selected.add(next);
    }

    return selected;
  }
}
