package model;

import solid.Solid;
import transforms.Point3D;

import java.util.ArrayList;
import java.util.List;

public class Axis extends Solid {
    private final List<Integer> colors = new ArrayList<>();
    public Axis(){
        vb.add(new Point3D(0,0,0));
        vb.add(new Point3D(1,0,0)); //x
        vb.add(new Point3D(0,1,0)); //y
        vb.add(new Point3D(0,0,1)); //z

        ib.add(0);
        ib.add(1);
        ib.add(0);
        ib.add(2);
        ib.add(0);
        ib.add(3);

        colors.add(0xFFFF0000);
        colors.add(0xFF00FF00);
        colors.add(0xFF0000FF);
    }
    public int getColor(int index){
        return colors.get(index);
    }
}
