package clip;

import model.Line;
import model.Point2D;
import model.Polygon;
import raster.Raster;

public class CohenClipper {
    Polygon clipPolygon;
    Point2D A = new Point2D(200, 450);
    Point2D B = new Point2D(600, 450);
    Point2D C = new Point2D(600, 150);
    Point2D D = new Point2D(200, 150);
    int xMin = A.getX();
    int xMax = B.getX();
    int yMin = D.getY();
    int yMax = A.getY();
    final int INSIDE = 0;
    final int TOP = 1;
    final int BOTTOM = 2;
    final int RIGHT = 4;
    final int LEFT = 8;

    public CohenClipper() {
        Polygon polygon = new Polygon();
        polygon.addPoint(A);
        polygon.addPoint(B);
        polygon.addPoint(C);
        polygon.addPoint(D);
        this.clipPolygon = polygon;
    }

    public Polygon getClipPolygon() {
        return clipPolygon;
    }

    public int computeBits(int x, int y) {
        int code = INSIDE; //prirazeni bitovych kodu
        if (x < xMin) code |= LEFT;
        if (x > xMax) code |= RIGHT;
        if (y < yMin) code |= TOP;
        if (y > yMax) code |= BOTTOM;
        return code;
    }

    public Line clip(Line line) {
        int x1 = line.getStart().getX();
        int y1 = line.getStart().getY();
        int x2 = line.getEnd().getX();
        int y2 = line.getEnd().getY();
        int code1 = computeBits(x1, y1);
        int code2 = computeBits(x2, y2);
        while (true) {
            //body jsou uvnitr, vracim usecku
            if ((code1 | code2) == 0) return new Line(new Point2D(x1, y1), new Point2D(x2, y2));
            //neni uvnitr, nevracim nic
            if ((code1 & code2) != 0) return null;
            int outCode = (code1 != 0) ? code1 : code2;
            int x = 0;
            int y = 0;

            //mam bod mimo okno, zjistim, za jakou je hranou a orezavam na minima nebo maxima te hrany
            if ((outCode & TOP) != 0) {
                x = x1 + (int) Math.round((x2 - x1) * (double) (yMin - y1) / (y2 - y1));
                y = yMin;
            } else if ((outCode & BOTTOM) != 0) {
                x = x1 + (int) Math.round((x2 - x1) * (double) (yMax - y1) / (y2 - y1));
                y = yMax;
            } else if ((outCode & RIGHT) != 0) {
                y = y1 + (int) Math.round((y2 - y1) * (double) (xMax - x1) / (x2 - x1));
                x = xMax;
            } else if ((outCode & LEFT) != 0) {
                y = y1 + (int) Math.round((y2 - y1) * (double) (xMin - x1) / (x2 - x1));
                x = xMin;
            }

            if (outCode == code1) {
                x1 = x;
                y1 = y;
                code1 = computeBits(x1, y1);
            } else {
                x2 = x;
                y2 = y;
                code2 = computeBits(x2, y2);
            }
        }
    }

}
