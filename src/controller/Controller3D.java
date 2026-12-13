package controller;

import solid.Axis;
import rasterize.LineRasterizer;
import rasterize.LineRasterizerTrivial;
import renderer.Renderer;
import solid.*;
import transforms.*;
import view.Panel;

import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;

public class Controller3D {
    private final Panel panel;
    // Rasterizers
    private LineRasterizerTrivial lineRasterizerTrivial;
    // Renderers
    private Renderer renderer;
    // Solids
    private Solid arrow;
    private Solid cube;
    private Solid cone;
    private Solid ball;
    private Solid curve;
    private Solid axis;
    private Solid selected;
    private List<Solid> selectable;
    private List<Solid> solids;

    private Camera camera;
    private Mat4 proj;
    private boolean isProj = true;
    private boolean isTranslating = true;

    private float angle = 0f;

    private int X, Y;
    private int selectedIndex = 0;

    public Controller3D(Panel panel) {
        this.panel = panel;

        // vytvořím kameru
        camera = new Camera()
                .withPosition(new Vec3D(0.2, -1.5, 1))
                .withAzimuth(Math.toRadians(90))
                .withZenith(Math.toRadians(-23))
                .withFirstPerson(true);

        // vytvořím projekční matici
        proj = new Mat4PerspRH(
                Math.toRadians(90),
                panel.getRaster().getHeight() / (double) panel.getRaster().getWidth(),
                0.1,
                100
                );

        // Rasterizers
        lineRasterizerTrivial = new LineRasterizerTrivial(panel.getRaster());
        // Renderer
        renderer = new Renderer(
                panel.getRaster().getWidth(),
                panel.getRaster().getHeight(),
                lineRasterizerTrivial,
                camera.getViewMatrix(),
                proj
        );

        // Solids
        arrow = new Arrow();
        cube = new Cube();
        cone = new Cone(0.5, 1, 15);
        ball = new Ball(0.6, 10, 20);
        curve = new CurveBezier(cube.getVb().getFirst(), new Point3D(1, 10, -2), new Point3D(5, -2, 3), cube.getVb().get(5));
        axis = new Axis();
        solids = new ArrayList<>();
        solids.add(arrow);
        solids.add(cube);
        solids.add(cone);
        solids.add(ball);
        solids.add(curve);
        solids.add(axis);
        selectable = new ArrayList<>();
        selectable.add(arrow);
        selectable.add(cube);
        selectable.add(cone);
        selectable.add(ball);
        selected = selectable.getFirst();

        initListeners();

        drawScene();
    }

    private void initListeners() {
        panel.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if(e.getKeyCode() == KeyEvent.VK_P){
                    isProj = !isProj;
                    changeProj();
                }
                if(e.getKeyCode() == KeyEvent.VK_M){
                    isTranslating = !isTranslating;
                }

                if(e.getKeyCode() == KeyEvent.VK_SPACE){
                    selected = switchSelected();
                }

                if(e.getKeyCode() == KeyEvent.VK_A)
                    camera = camera.left(0.5);
                if(e.getKeyCode() == KeyEvent.VK_D)
                    camera = camera.right(0.5);
                if(e.getKeyCode() == KeyEvent.VK_W)
                    camera = camera.forward(0.5);
                if(e.getKeyCode() == KeyEvent.VK_S)
                    camera = camera.backward(0.5);
                if(e.getKeyCode() == KeyEvent.VK_SHIFT)
                    camera = camera.up(0.5);
                if(e.getKeyCode() == KeyEvent.VK_CONTROL)
                    camera = camera.down(0.5);
                if(e.getKeyCode() == KeyEvent.VK_E)
                    camera = camera.addAzimuth(-0.5);
                if(e.getKeyCode() == KeyEvent.VK_Q)
                    camera = camera.addAzimuth(0.5);

                angle = 0.10f;
                if(e.getKeyCode() == KeyEvent.VK_LEFT)
                    if(isTranslating)
                        selected.translateX(0.05);
                    else
                        selected.rotateZ(-angle);
                if(e.getKeyCode() == KeyEvent.VK_RIGHT)
                    if(isTranslating)
                        selected.translateX(-0.05);
                    else
                        selected.rotateZ(angle);
                if(e.getKeyCode() == KeyEvent.VK_UP)
                    if(isTranslating)
                        selected.translateY(0.05);
                    else
                        selected.rotateY(angle);
                if(e.getKeyCode() == KeyEvent.VK_DOWN)
                    if(isTranslating)
                        selected.translateY(-0.05);
                    else
                        selected.rotateY(-angle);
                if(e.getKeyCode() == KeyEvent.VK_PAGE_UP)
                    if(isTranslating)
                        selected.translateZ(0.05);
                    else
                        selected.rotateX(-angle);
                if(e.getKeyCode() == KeyEvent.VK_PAGE_DOWN)
                    if(isTranslating)
                        selected.translateZ(-0.05);
                    else
                        selected.rotateX(angle);

                if(e.getKeyCode() == KeyEvent.VK_ADD)
                    selected.scale(1.5);
                if(e.getKeyCode() == KeyEvent.VK_SUBTRACT)
                    selected.scale(0.5);

                renderer.setView(camera.getViewMatrix());
                drawScene();
            }
        });

        panel.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                Y = e.getY();
                X = e.getX();
            }
        });
        panel.addMouseMotionListener(new MouseAdapter() {
            @Override
            public void mouseDragged(MouseEvent e) {

                int y = e.getY();
                int x = e.getX();
                if (y < Y) {
                    camera = camera.addZenith(0.008);
                } else if (y > Y) {
                    camera = camera.addZenith(-0.008);
                }
                if (x < X) {
                    camera = camera.addAzimuth(0.008);
                } else if (x > X) {
                    camera = camera.addAzimuth(-0.008);
                }

                Y = y;
                X = x;

                renderer.setView(camera.getViewMatrix());
                drawScene();
            }
        });
    }

    private void drawScene() {
        panel.getRaster().clear();

        for (Solid s : solids){
            if(s == selected){
                s.setColor(0xFFFFFF00);
            }
            renderer.render(s);
        }

        panel.repaint();
    }

    private void changeProj(){
        double aspect = panel.getRaster().getHeight() / (double) panel.getRaster().getWidth();
        if (isProj) {
            proj = new Mat4PerspRH(Math.toRadians(90), aspect, 0.1, 100.0);
        } else {
            double viewWidth = 10.0;
            proj = new Mat4OrthoRH(viewWidth, viewWidth * aspect, 0.1, 100.0);
        }
        renderer.setProj(proj);
    }

    private Solid switchSelected(){
        selected.setColor(0xFFFFFFFF);
        selectedIndex++;
        return selectable.get((selectedIndex)%selectable.size());
    }
}
