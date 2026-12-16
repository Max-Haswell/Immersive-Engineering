package com.google.common.collect;
import java.util.*;
public class ArrayListMultimap<K,V> {
 private final Map<K,List<V>> data=new LinkedHashMap<K,List<V>>();
 public static <K,V> ArrayListMultimap<K,V> create(){return new ArrayListMultimap<K,V>();}
 public void put(K key,V value){get(key).add(value);}
 public List<V> get(K key){if(!data.containsKey(key))data.put(key,new ArrayList<V>());return data.get(key);}
 public Set<K> keySet(){return data.keySet();}
 public boolean containsKey(K key){return data.containsKey(key) && !data.get(key).isEmpty();}
}
