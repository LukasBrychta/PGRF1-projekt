package solid;

import transforms.Point3D;
public class Cube extends Solid {
    public Cube(){
        //vb1
        vb.add(new Point3D(-0.5, -0.5, -0.5));
        //vb2
        vb.add(new Point3D(0.5, -0.5, -0.5));
        //vb3
        vb.add(new Point3D(0.5,  0.5, -0.5));
        //vb4
        vb.add(new Point3D(-0.5,  0.5, -0.5));
        //vb5
        vb.add(new Point3D(-0.5, -0.5,  0.5));
        //vb6
        vb.add(new Point3D(0.5,  -0.5,  0.5));
        //vb7
        vb.add(new Point3D(0.5,  0.5,  0.5));
        //vb8
        vb.add(new Point3D(-0.5,  0.5,  0.5));

        //spodni zakladna
        ib.add(0);
        ib.add(1);
        ib.add(1);
        ib.add(2);
        ib.add(2);
        ib.add(3);
        ib.add(3);
        ib.add(0);
        //horni zakladna
        ib.add(4);
        ib.add(5);
        ib.add(5);
        ib.add(6);
        ib.add(6);
        ib.add(7);
        ib.add(7);
        ib.add(4);
        //hrany
        ib.add(0);
        ib.add(4);
        ib.add(1);
        ib.add(5);
        ib.add(2);
        ib.add(6);
        ib.add(3);
        ib.add(7);
    }
}
