package solid;

import transforms.Cubic;
import transforms.Point3D;

public class CurveBezier extends Solid {
    private Point3D p1;
    private Point3D p2;
    private Point3D p3;
    private Point3D p4;

    public CurveBezier(Point3D p1, Point3D p2, Point3D p3, Point3D p4) {
        this.p1 = p1;
        this.p2 = p2;
        this.p3 = p3;
        this.p4 = p4;

        Cubic cubic = new Cubic(Cubic.BEZIER, p1, p2, p3, p4);

        int n = 100;
        for (int i = 0; i <= n; i++) {
            double t = i / (double) n;
            vb.add(cubic.compute(t));
        }

        for (int i = 0; i < vb.size() - 1; i++) {
            ib.add(i);
            ib.add(i + 1);
        }
    }
}
