package renderer;

import model.Line;
import model.Point2D;
import rasterize.LineRasterizer;
import rasterize.LineRasterizerTrivial;
import solid.Solid;
import transforms.Mat4;
import transforms.Point3D;
import transforms.Vec3D;

public class Renderer {
    private int width, height;
    private LineRasterizerTrivial lineRasterizerTrivial;

    private Mat4 view, proj;

    public Renderer(int width, int height, LineRasterizerTrivial lineRasterizerTrivial, Mat4 view, Mat4 proj) {
        this.width = width;
        this.height = height;
        this.lineRasterizerTrivial = lineRasterizerTrivial;
        this.view = view;
        this.proj = proj;
    }


    public void render(Solid solid) {

        for(int i = 0; i < solid.getIb().size() - 1; i += 2) {
            int indexA = solid.getIb().get(i);
            int indexB = solid.getIb().get(i + 1);

            Point3D pA = solid.getVb().get(indexA);
            Point3D pB = solid.getVb().get(indexB);

//            // Model space -> world space
//            pA = pA.mul(solid.getModel());
//            pB = pB.mul(solid.getModel());
//            // World space -> view space
//            pA = pA.mul(view);
//            pB = pB.mul(view);
//            // View space -> clip space
//            pA = pA.mul(proj);
//            pB = pB.mul(proj);

            // MVP
            // Zamyslete se nad optimalizací
            pA = pA.mul(solid.getModel()).mul(view).mul(proj);
            pB = pB.mul(solid.getModel()).mul(view).mul(proj);

            // TODO: ořezání

            // TODO: dehomogenizace
            // pozor na dělení nulou
            // Po dehomogenizaci je vhodné zavolat point.ingoreW() a dále pracovat s instancí třídy Vec3D
            Vec3D vA = pA.mul( 1 / pA.getW()).ignoreW();
            Vec3D vB = pB.mul( 1 / pB.getW()).ignoreW();

            // TODO: transformace do okna obrazovky
            // Chce to samostatnout metodu
            vA = vA.mul(new Vec3D(1, -1, 1))
                    .add(new Vec3D(1, 1, 0))
                    .mul(new Vec3D((width - 1) / 2.d, (height - 1) / 2.d, 1));

            vB = vB.mul(new Vec3D(1, -1, 1))
                    .add(new Vec3D(1, 1, 0))
                    .mul(new Vec3D((width - 1) / 2.d, (height - 1) / 2.d, 1));

            // rasterizace
            Point2D A = new Point2D((int) Math.round(vA.getX()), (int) Math.round(vA.getY()));
            Point2D B = new Point2D((int) Math.round(vB.getX()), (int) Math.round(vB.getY()));
            lineRasterizerTrivial.rasterize(
                    new Line(A, B)
                    /*(int) Math.round(vA.getX()),
                    (int) Math.round(vA.getY()),
                    (int) Math.round(vB.getX()),
                    (int) Math.round(vB.getY())*/
            );
        }
    }

    public void setView(Mat4 view) {
        this.view = view;
    }

    public void setProj(Mat4 proj) {
        this.proj = proj;
    }
}
