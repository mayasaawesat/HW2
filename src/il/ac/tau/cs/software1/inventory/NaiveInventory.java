package il.ac.tau.cs.software1.inventory;

import java.util.Arrays;

/*
 * A simple array-based Inventory (Question 6).
 */
public class NaiveInventory implements Inventory {

	private static final int INITIAL_CAPACITY = 100;

	private Collectible[] CollArr;
	private int count;
	//       - an array of Collectibles (it may be larger than the number of items actually stored)
	//       - an int that counts how many items are actually stored

	public NaiveInventory() {
	   CollArr=new Collectible[INITIAL_CAPACITY];
	  	count=0;

	}

	@Override
	public void collect(Collectible collectible) {
		if (count==CollArr.length){
		Collectible[] CollArr2=new Collectible[2*CollArr.length];
		for (int i=0;i<CollArr.length;i++){
			CollArr2[i]=CollArr[i];
		}
		CollArr=CollArr2;
		CollArr[count]=collectible;
			count++;
		}
		else{
			CollArr[count]=collectible;
			count++;
		}
	}

	@Override
	public float getTotalWeight() {
		float TotalWeight=0.f;
		for(int i=0;i<count;i++){
			TotalWeight+=CollArr[i].getWeight();
		}
		return TotalWeight;
	}

	@Override
	public int getCurrentCount() {
		
		return count;
	}

	// Returns the array of Collectibles that is stored in the field of this class
	public Collectible[] getCollArr() {
		return CollArr;
	}
}
