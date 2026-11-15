package controller;

import clip.CohenClipper;
import clip.HodgmanClipper;
import fill.ScanLineFill;
import model.Line;
import fill.Filler;
import fill.SeedFill;
import model.Edge;
import model.Point2D;
import model.Polygon;
import rasterize.LineRasterizer;
import rasterize.LineRasterizerTrivial;
import rasterize.PolygonRasterizer;
import view.Panel;

import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;

public class Controller2D {
    private final Panel panel;
    private Point2D mousePosition;

    // Rasterizers
    private LineRasterizer lineRasterizer;
    private PolygonRasterizer polygonRasterizer;

    private ArrayList<Polygon> polygons;
    private ArrayList<Line> lines;
    private Polygon polygon;
    private Line line;
    private ArrayList<Point2D> seeds;

    // Fillers
    private SeedFill seedFiller;
    private ScanLineFill scanLineFiller;

    // Clippers
    private CohenClipper cohenClipper;
    private HodgmanClipper hodgmanClipper;

    public Controller2D(Panel panel) {
        this.panel = panel;
        lineRasterizer = new LineRasterizerTrivial(panel.getRaster());
        polygonRasterizer = new PolygonRasterizer(lineRasterizer);

        // Fillers
        seedFiller = new SeedFill(panel.getRaster());
        scanLineFiller = new ScanLineFill(panel.getRaster(), polygonRasterizer);

        //Clippers
        cohenClipper = new CohenClipper();
        hodgmanClipper = new HodgmanClipper();

        polygons = new ArrayList<>();
        lines = new ArrayList<>();
        polygon = new Polygon();
        line = new Line();
        seeds = new ArrayList<>();
        initListeners();

        drawScene();
    }

    private enum Mode {
        LINE,
        POLYGON
    }

    private enum FillMode {
        SEED,
        SCAN
    }

    private enum ClipMode {
        NONE,
        COHEN_CLIPPER,
        HODGMAN_CLIPPER,
    }

    FillMode fillMode = FillMode.SEED;
    Mode mode = Mode.LINE;
    ClipMode clipMode = ClipMode.NONE;

    private void initListeners() {
        panel.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                if (mode == Mode.LINE && e.getButton() == MouseEvent.BUTTON1) {
                    Point2D end = new Point2D(e.getX(), e.getY());
                    if (line.getStart() != null) { //Ukončení a přidání úsečky do listu
                        if (e.isShiftDown()) {
                            end = snapTo45Degrees(line.getStart(), end);
                        }
                        line.setEnd(end);
                        lines.add(line);
                        line = new Line();
                    } else { //Start nové úsečky
                        line.setStart(new Point2D(e.getX(), e.getY()));
                    }
                }
                if (mode == Mode.POLYGON && e.getButton() == MouseEvent.BUTTON1) {
                    Point2D point = new Point2D(e.getX(), e.getY()); //Vytváření polygonu, přidání bodu do polygonu
                    if (e.isShiftDown() && polygon.getSize() > 0) {
                        point = snapTo45Degrees(polygon.getPoint(polygon.getSize() - 1), point);
                    }
                    polygon.addPoint(point);
                }
                if (e.getButton() == MouseEvent.BUTTON3 && fillMode == FillMode.SEED) {
                    seeds.add(new Point2D(e.getX(), e.getY()));
                    drawScene();
                }
            }
        });
        panel.addMouseMotionListener(new MouseAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                Point2D currentMouse = new Point2D(e.getX(), e.getY());
                if (mode == Mode.LINE) {
                    if (e.isShiftDown() && line.getStart() != null) {
                        line.setEnd(snapTo45Degrees(line.getStart(), currentMouse));
                    } else
                        line.setEnd(currentMouse);
                }
                if (mode == Mode.POLYGON) {
                    mousePosition = new Point2D(e.getX(), e.getY()); //Mousetracking pro pružné vykreslování
                    if (e.isShiftDown() && polygon.getSize() > 0) {
                        mousePosition = snapTo45Degrees(polygon.getPoint(polygon.getSize() - 1), currentMouse);
                    } else
                        mousePosition = currentMouse;
                }
                drawScene();
            }
        });

        panel.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) { //Keybindy
                if (e.getKeyChar() == 'c') {
                    System.out.print("c pressed. ");
                    hodgmanClipper.setClipPolygon(null);
                    panel.getRaster().clear();
                    polygons.clear();
                    lines.clear();
                    seeds.clear();
                    panel.repaint();
                }
                if (e.getKeyChar() == 'p') {
                    System.out.print("p pressed. ");
                    mode = Mode.POLYGON;
                }
                if (e.getKeyChar() == 'l') {
                    System.out.print("l pressed. ");
                    if (mode == Mode.POLYGON) {
                        polygon.setFilled(fillMode == FillMode.SCAN);
                        if (clipMode == ClipMode.HODGMAN_CLIPPER && hodgmanClipper.getClipPolygon() == null) {
                            hodgmanClipper.setClipPolygon(polygon);
                        } else {
                            polygons.add(polygon);
                        }
                        polygon = new Polygon();
                        mousePosition = null;
                        drawScene();
                    }
                    mode = Mode.LINE;
                }
                if (e.getKeyChar() == '+' || e.getKeyChar() == '1') {
                    fillMode = FillMode.SEED;
                    System.out.print("Fill set to seedFill; ");
                }
                if (e.getKeyChar() == 'ě' || e.getKeyChar() == '2') {
                    fillMode = FillMode.SCAN;
                    System.out.print("Fill set to scanLine; ");
                }
                if (e.getKeyChar() == 'š' || e.getKeyChar() == '3') {
                    clipMode = ClipMode.COHEN_CLIPPER;
                    System.out.print("Cohen clipper; ");
                    drawScene();
                }
                if (e.getKeyChar() == 'č' || e.getKeyChar() == '4') {
                    clipMode = ClipMode.HODGMAN_CLIPPER;
                    System.out.print("Hodgman clipper; ");
                    drawScene();
                }
                if (e.getKeyChar() == 'é' || e.getKeyChar() == '0') {
                    clipMode = ClipMode.NONE;
                    System.out.print("NO clipping");
                    drawScene();
                }
                if (e.getKeyCode() == KeyEvent.VK_ENTER && mode == Mode.POLYGON) { //Ukládání polygou a vytvoření nového.
                    polygon.setFilled(fillMode == FillMode.SCAN);
                    if (clipMode == ClipMode.HODGMAN_CLIPPER && hodgmanClipper.getClipPolygon() == null) {
                        hodgmanClipper.setClipPolygon(polygon);
                    } else {
                        polygons.add(polygon);
                    }
                    polygon = new Polygon();
                    mousePosition = null;
                    drawScene();
                }
            }
        });
    }

    private void drawScene() {
        panel.getRaster().clear();

        for (Line l : lines) {
            if (clipMode == ClipMode.COHEN_CLIPPER) {
                Line clipL = cohenClipper.clip(l);
                if (clipL != null) lineRasterizer.rasterize(clipL);
            } else lineRasterizer.rasterize(l);
            //Vykreslení hotových úseček
        }

        //Vykreslení hotových polygonů
        for (Polygon p : polygons) {
            if (clipMode == ClipMode.HODGMAN_CLIPPER && hodgmanClipper != null) {
                p = hodgmanClipper.clip(p);
            }
            if (p != null) {
                if (p.isFilled()) {
                    scanLineFiller.setPolygon(p);
                    scanLineFiller.fill();
                } else {
                    polygonRasterizer.rasterize(p);
                }
            }
        }
        if (clipMode == ClipMode.COHEN_CLIPPER) {
            lineRasterizer.setColor(0xFFFF0000);
            Polygon clipPolygon = cohenClipper.getClipPolygon();
            polygonRasterizer.rasterize(clipPolygon); //vykresleni orezavaciho ctverce
            lineRasterizer.setColor(0xFFFFFFFF);
        }
        if (clipMode == ClipMode.HODGMAN_CLIPPER && hodgmanClipper.getClipPolygon() != null) {
            lineRasterizer.setColor(0xFFFF0000);
            Polygon clipPolygon = hodgmanClipper.getClipPolygon();
            polygonRasterizer.rasterize(clipPolygon); //vykresleni orezavaciho polygonu
            lineRasterizer.setColor(0xFFFFFFFF);
        }

        //jedotlivé startovní body pro seed fill
        for (Point2D s : seeds) {
            seedFiller.setSeed(s);
            seedFiller.fill();
        }

        if (line.getStart() != null && line.getEnd() != null) { //Pružné vykreslení rozpracované úsečky
            lineRasterizer.rasterize(line);
        }

        if (polygon.getSize() > 0 && mousePosition != null) {
            polygonRasterizer.rasterize(polygon); //Vykreslení rozpracovaného polygonu a pružné úsečky z okrajových bodů k pozici myši.
            lineRasterizer.rasterize(new Line(polygon.getPoint(polygon.getSize() - 1), mousePosition));
            lineRasterizer.rasterize(new Line(mousePosition, polygon.getPoint(0)));
        }

        panel.repaint();
    }

    private Point2D snapTo45Degrees(Point2D start, Point2D end) {
        //Rozdilove vektory
        double dx = end.getX() - start.getX();
        double dy = end.getY() - start.getY();
        //Zjistit polomer
        double r = Math.sqrt(dx * dx + dy * dy);
        if (r == 0) return end;
        //Uhel v radianech
        double angle = Math.atan2(dy, dx);
        //Zaokrouhlit na 45 stupnu
        double step = Math.PI / 4;
        double snappedAngle = Math.round(angle / step) * step;
        //Nove souradnice podle uhlu
        int x = start.getX() + (int) Math.round(r * Math.cos(snappedAngle));
        int y = start.getY() + (int) Math.round(r * Math.sin(snappedAngle));
        return new Point2D(x, y);
    }
}
