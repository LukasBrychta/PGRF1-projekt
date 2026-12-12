package renderer;

import solid.Axis;
import model.Line;
import model.Point2D;
import rasterize.LineRasterizerTrivial;
import solid.Solid;
import transforms.Mat4;
import transforms.Point3D;
import transforms.Vec3D;

import java.util.Optional;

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
        Mat4 MVP = (solid instanceof Axis)
                ? view.mul(proj)
                : solid.getModel().mul(view).mul(proj);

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
            // Zamyslete se nad optimalizací -> MVP matice staci vypocitat jednou
            pA = pA.mul(MVP);
            pB = pB.mul(MVP);

            // TODO: ořezání

            if(!isInside(pA) || !isInside(pB)){
                continue;
            }


            // TODO: dehomogenizace
            // pozor na dělení nulou
            Optional<Vec3D> optA = pA.dehomog();
            Optional<Vec3D> optB = pB.dehomog();
            if(optA.isEmpty() || optB.isEmpty()){
                continue;
            }

            // Po dehomogenizaci je vhodné zavolat point.ingoreW() a dále pracovat s instancí třídy Vec3D
            Vec3D vA = optA.get();
            Vec3D vB = optB.get();
            vA = pA.mul( 1 / pA.getW()).ignoreW();
            vB = pB.mul( 1 / pB.getW()).ignoreW();

            // TODO: transformace do okna obrazovky
            // Chce to samostatnout metodu
            vA = toWindow(vA);
            vB = toWindow(vB);

            //barvy os a solidu
            if (solid instanceof Axis axis) {
                lineRasterizerTrivial.setColor(axis.getColor(i / 2));
            } else {
                lineRasterizerTrivial.setColor(solid.getColor());
            }

            // rasterizace
            Point2D A = new Point2D((int) Math.round(vA.getX()), (int) Math.round(vA.getY()));
            Point2D B = new Point2D((int) Math.round(vB.getX()), (int) Math.round(vB.getY()));
            lineRasterizerTrivial.rasterize(
                    new Line(A, B)
            );
        }
    }

    public void setView(Mat4 view) {
        this.view = view;
    }

    public void setProj(Mat4 proj) {
        this.proj = proj;
    }

    private boolean isInside(Point3D point){
        double x = point.getX();
        double y = point.getY();
        double z = point.getZ();
        double w = point.getW();

        if(w>0){
            if (x >= -w && x<= w) {
                if (y >= -w && y<= w) {
                    return z >= 0 && z <= w;
                }
                return false;
            }
            return false;
        }
        return false;
    }

    private Vec3D toWindow(Vec3D v){
        return v.mul(new Vec3D(1,-1,1)).add(new Vec3D(1,1,0)).mul(new Vec3D((width - 1) / 2.0, (height - 1) / 2.0, 1));
    }
}
