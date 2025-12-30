package Model.Util;


import java.util.*;

public class RandomPositionGenerator implements Iterable<Vector2d>{
    private int maxWidth;
    private int maxHeight;
    private int grassCount;

    public RandomPositionGenerator(int maxWidth, int maxHeight, int grassCount) {
        this.maxWidth = maxWidth;
        this.maxHeight = maxHeight;
        this.grassCount = grassCount;
    }
    @Override
    public Iterator<Vector2d> iterator(){
        return new RandomPositionIterator();
    }
    private class RandomPositionIterator implements Iterator<Vector2d>{
        private final int positionsNum=maxWidth*maxHeight;
        private int produced=0;
        private final Random random = new Random();

        private final Map<Integer,Integer> swaps=new HashMap<>();

        @Override
        public boolean hasNext() {
            return produced<grassCount;
        }

        @Override
        public Vector2d next() {
            if(!hasNext()){
                throw new NoSuchElementException();
            }
            int i=produced;
            int r=i+random.nextInt(positionsNum-1);
            int valI=swaps.getOrDefault(i,i);
            int valR=swaps.getOrDefault(r,r);
            swaps.put(i,valR);
            swaps.put(r,valI);
            produced++;
            int chosenPosition=valR;
            int x=chosenPosition%maxWidth;
            int y=chosenPosition%maxHeight;
            return new Vector2d(x,y);
        }
    }
}
