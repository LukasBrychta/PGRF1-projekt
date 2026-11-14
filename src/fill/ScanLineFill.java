package fill;

import model.Edge;
import model.Point2D;
import model.Polygon;
import raster.Raster;
import rasterize.PolygonRasterizer;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class ScanLineFill implements Filler {
    private int fillColor;
    private Polygon polygon;
    private Raster raster;
    private PolygonRasterizer polygonRasterizer;

    public ScanLineFill(Raster raster, PolygonRasterizer polygonRasterizer) {
        setFillColor(0xff00ff00);
        this.raster = raster;
        this.polygonRasterizer = polygonRasterizer;
    }

    @Override
    public void fill() {
        if (polygon == null || polygon.getSize() < 3) return;

        List<Edge> edges = new ArrayList<>();
        for (int i = 0; i < polygon.getSize(); i++) {
            Point2D pointA = polygon.getPoint(i);
            Point2D pointB = polygon.getPoint((i + 1) % polygon.getSize());

            Edge edge = new Edge(pointA, pointB);
            if (!edge.isHorizontal()) {
                edge.orientate();
                edges.add(edge);
            }
        }

        // TODO: Musíme najít min a max Y
        int yMin = polygon.getPoint(0).getY();
        int yMax = yMin;
        for(Edge e : edges){
            if(yMax < e.getY1()) yMax = e.getY1();
            if(yMax < e.getY2()) yMax = e.getY2();
            if(yMin > e.getY1()) yMin = e.getY1();
            if(yMin > e.getY2()) yMin = e.getY2();
        }

        for (int y = yMin; y <= yMax; y++) {
            List<Integer> intersections = new ArrayList<>();

            // TODO: pro danou scan line se ptáme, jestli existuje
            // průsečík s hranou. S jakou???? Se všema!!!
            for(Edge edge : edges) {
                if(edge.isIntersection(y)) {
                    intersections.add(edge.getIntersection(y));
                }
                // TODO: spočítáme průsečík
                // TODO: průsečík uložíme - do seznamu průsečů
            }

            // Máme průsečíky
            // TODO: Spojíme lichý se sudým
            Collections.sort(intersections);
            for (int i = 0; i + 1 < intersections.size(); i+=2){
                int xStart = intersections.get(i);
                int xEnd = intersections.get(i+1);
                for(int x = xStart; x <= xEnd; x++) {
                    raster.setPixel(x, y, fillColor);
                }
            }
        }

        // TODO: Obtáhneme polygon
        polygonRasterizer.rasterize(polygon);

    }

    @Override
    public void setFillColor(int color) {
        this.fillColor = color;
    }

    public void setPolygon(Polygon polygon) {
        this.polygon = polygon;
    }
}
