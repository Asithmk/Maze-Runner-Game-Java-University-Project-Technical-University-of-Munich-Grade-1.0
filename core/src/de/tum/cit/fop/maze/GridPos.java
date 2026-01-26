package de.tum.cit.fop.maze;

import java.text.ParseException;

public record GridPos(
        int x,
        int y
) {

    @Override
    public int hashCode() {
        return x<<16+(y&0xffff);
    }

    public static GridPos fromString(String s) {
        if (s.matches("[0-9]+,[0-9]+")) {
            String[] strCoords = s.split(",");
            return new GridPos(Integer.parseInt(strCoords[0]),Integer.parseInt(strCoords[1]));
        } else throw new IllegalArgumentException("GridPos: Could not convert the String: "+s+" as it is not of form '[0-9]+,[0-9]+'");
    }

    public String toString() {
        return "X:"+x+", Y:"+y;
    }

    public boolean equals(Object obj) {
        if (obj == this) return true;
        if (obj.getClass() != getClass()) return false;
        GridPos gp = (GridPos)obj;
        return (x == gp.x && y == gp.y);
    }

    public GridPos add(GridPos gp) {
        return new GridPos(gp.x+x,gp.y+y);
    }

    /**
     * Returns an adjacent gridPos
     * @param i Chooses the direction. 0<=i<4: Direct neighbors, 4<=i<8: Diagonal neighbors
     * @return New adjacent GridPos Object
     */
    public GridPos neighbor(int i) {
        return switch (i) {
            case 0 -> new GridPos(x()+1,y());
            case 1 -> new GridPos(x()-1,y());
            case 2 -> new GridPos(x(),y()+1);
            case 3 -> new GridPos(x(),y()-1);
            case 4 -> new GridPos(x()+1,y()+1);
            case 5 -> new GridPos(x()+1,y()-1);
            case 6 -> new GridPos(x()-1,y()+1);
            case 7 -> new GridPos(x()-1,y()-1);
            default->this;
        };
    }

}
