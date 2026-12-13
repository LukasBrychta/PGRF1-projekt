package solid;

import transforms.*;

import java.util.ArrayList;
import java.util.List;

public abstract class Solid {
    protected List<Point3D> vb = new ArrayList<>();
    protected List<Integer> ib = new ArrayList<>();
    protected int color = 0xFFFFFFFF;

    public int getColor() {
        return color;
    }

    public void setColor(int color) {
        this.color = color;
    }

    protected Mat4 model = new Mat4Identity();

    public List<Point3D> getVb() {
        return vb;
    }

    public List<Integer> getIb() {
        return ib;
    }

    public Mat4 getModel() {
        return model;
    }

    public void setModel(Mat4 model) {
        this.model = model;
    }

    public void translateX(double x) {
        model = model.mul(new Mat4Transl(x, 0, 0));
    }

    public void translateY(double y) {
        model = model.mul(new Mat4Transl(0, y, 0));
    }

    public void translateZ(double z) {
        model = model.mul(new Mat4Transl(0, 0, z));
    }

    public void scale(double scale) {
        model = new Mat4Scale(scale).mul(model);
    }

    public void rotateX(double a) {
        double tx = model.get(3, 0);
        double ty = model.get(3, 1);
        double tz = model.get(3, 2);
        model = model.mul(new Mat4Transl(-tx, -ty, -tz)).mul(new Mat4RotX(a)).mul(new Mat4Transl(tx, ty, tz));
    }

    public void rotateY(double a) {
        double tx = model.get(3, 0);
        double ty = model.get(3, 1);
        double tz = model.get(3, 2);
        model = model.mul(new Mat4Transl(-tx, -ty, -tz)).mul(new Mat4RotY(a)).mul(new Mat4Transl(tx, ty, tz));
    }

    public void rotateZ(double a) {
        double tx = model.get(3, 0);
        double ty = model.get(3, 1);
        double tz = model.get(3, 2);
        model = model.mul(new Mat4Transl(-tx, -ty, -tz)).mul(new Mat4RotZ(a)).mul(new Mat4Transl(tx, ty, tz));
    }


}
