package business.Features;

import java.io.Serializable;

public class Pair<K, V> implements Serializable {
	private static final long serialVersionUID = 1L;
	
	protected K key;
	protected V value;
	public K getKey() { return key; }
	public V getValue() { return value; }
	public Pair(K key, V value) {
		this.key = key;
		this.value = value;
	}
}
