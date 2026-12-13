package solid;

import transforms.Point3D;

public class Cone extends Solid {
    public Cone(double radius, double height, int segments) {
        double halfH = height / 2;
        //spicka kuzelu
        vb.add(new Point3D(0, 0, halfH));

        //body podstavy
        for (int i = 0; i < segments; i++) {
            double angle = 2 * Math.PI * i / segments;
            double x = radius * Math.cos(angle);
            double y = radius * Math.sin(angle);
            vb.add(new Point3D(x, y, -halfH));

            int current = i + 1;
            int next = (i + 1) % segments + 1;

            //hrany podstavy
            ib.add(current);
            ib.add(next);

            //hrany ze spicky
            ib.add(0);
            ib.add(current);
        }
    }
}
