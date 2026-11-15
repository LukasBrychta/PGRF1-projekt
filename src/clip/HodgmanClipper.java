package clip;

import model.Edge;
import model.Point2D;
import model.Polygon;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class HodgmanClipper {
    Polygon clipPolygon;

    public HodgmanClipper() {
    }

    ;

    public HodgmanClipper(Polygon clipPolygon) {
        this.clipPolygon = clipPolygon;
    }

    public Polygon getClipPolygon() {
        return clipPolygon;
    }

    public void setClipPolygon(Polygon polygon) {
        this.clipPolygon = polygon;
    }

    public Polygon clip(Polygon polygonIn) {
        if (clipPolygon == null) return polygonIn;
        List<Edge> clipEdges = new ArrayList<>();
        List<Point2D> clipPoints = new ArrayList<>(clipPolygon.getPoints());
        List<Point2D> pointsIn = new ArrayList<>(polygonIn.getPoints());
        List<Point2D> pointsOut = new ArrayList<>();

        //Gausova formule
        double area = 0;
        for (int i = 0; i < clipPoints.size(); i++) {
            Point2D p1 = clipPoints.get(i);
            Point2D p2 = clipPoints.get((i + 1) % clipPoints.size());
            area += (double) (p2.getX() - p1.getX()) * (p2.getY() + p1.getY());
        }
        //Zjistime, zda je polygon CW nebo CCW, kdyztak otocime
        if (area > 0) Collections.reverse(clipPoints);

        for (int i = 0; i < clipPoints.size(); i++) { //ziskat edges z orezavaciho polygonu
            Point2D pointA = clipPoints.get(i);
            Point2D pointB = clipPoints.get((i + 1) % clipPolygon.getSize());
            Edge edge = new Edge(pointA, pointB);
            clipEdges.add(edge);
        }

        for (Edge e : clipEdges) {
            pointsOut.clear();
            if (pointsIn.isEmpty()) break;
            Point2D v1 = pointsIn.getLast();
            for (Point2D v2 : pointsIn) {
                if (isInside(e, v2)) {
                    if (!isInside(e, v1)) {
                        pointsOut.add(intersection(v1, v2, e)); //Zjistit prusecik mezi orezavaci hranou a body usecky polygonu
                    }
                    pointsOut.add(v2);
                } else {
                    if (isInside(e, v1)) {
                        pointsOut.add(intersection(v1, v2, e));
                    }
                }
                v1 = v2;
            }
            pointsIn = new ArrayList<>(pointsOut);
        }

        Polygon polygon = new Polygon();
        for (Point2D p : pointsIn) {
            polygon.addPoint(p);
        }
        polygon.setFilled(polygonIn.isFilled());
        return polygon;
    }

    public boolean isInside(Edge edge, Point2D point) {
        // 1. spočítáme tečný vektor
        int tx = edge.getX2() - edge.getX1();
        int ty = edge.getY2() - edge.getY1();

        // 2. spočítáme normálu
        double nx = -ty;
        double ny = tx;
        double nL = Math.sqrt(nx * nx + ny * ny);
        nx = nx / nL;
        ny = ny / nL;

        // 3. Spočítáme vektor k bodu P (kam jsem kliknul)
        double vx = point.getX() - edge.getX1();
        double vy = point.getY() - edge.getY1();
        double vL = Math.sqrt(vx * vx + vy * vy);
        vx = vx / vL;
        vy = vy / vL;

        // 4. Skalární součin
        double dot = nx * vx + ny * vy;

        // 5. Porovnat znamenáko výsledku skalárního součinu (úhel)
        // rozhodnout, jestli je vlevo nebo vpravo
        if (dot < 0) {
            return false;
        } else {
            return true;
        }
    }

    public Point2D intersection(Point2D v1, Point2D v2, Edge edge) {
        double x1 = v1.getX();
        double y1 = v1.getY();
        double x2 = v2.getX();
        double y2 = v2.getY();
        double x3 = edge.getX1();
        double y3 = edge.getY1();
        double x4 = edge.getX2();
        double y4 = edge.getY2();

        //jmenovatel
        double d = (x1 - x2) * (y3 - y4) - (y1 - y2) * (x3 - x4);
        if (d == 0) return v2;

        double a = x1 * y2 - y1 * x2;
        double b = x3 * y4 - y3 * x4;

        //prusecik hrany a usecky kde v1 je start a v2 konec
        double px = (a * (x3 - x4) - (x1 - x2) * b) / d;
        double py = (a * (y3 - y4) - (y1 - y2) * b) / d;

        return new Point2D((int) Math.round(px), (int) Math.round(py));
    }

}
