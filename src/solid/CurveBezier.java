package solid;

import transforms.Cubic;

public class CurveBezier extends Solid{
    public CurveBezier(){
        /*
        Point3D
        Point3D
        ...
         */

        Cubic cubic = new Cubic();

        int n = 100;
        for(...){
            double t = i /(double)n;

            vb.add(cubic.compute(t));
        }

        for(int i = 0;i < vb.size() - 1; i++){
            addIndices(i, i+1);
        }
    }
}
