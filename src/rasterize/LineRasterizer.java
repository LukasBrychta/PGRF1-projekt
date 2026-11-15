package rasterize;

import model.Line;
import raster.Raster;

public abstract class LineRasterizer {
    protected Raster raster;
    protected int color = 0xFFFFFFFF;

    public LineRasterizer(Raster raster) {
        this.raster = raster;
    }

    public void rasterize(Line line) {
        System.out.println("rasterize predek");
    }

    public void setColor(int color){
        this.color = color;
    }
}
