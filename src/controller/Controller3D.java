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
    private List<Solid> selectable;
    private List<Solid> solids;

    private Camera camera;
    private Mat4 proj;

    private float angle = 0f;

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
        Solid selected = selectable.getFirst();

        initListeners();

        drawScene();
    }

    private void initListeners() {
        panel.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if(e.getKeyCode() == KeyEvent.VK_R) {
                    angle += 0.15f;

                    Mat4 model = new Mat4Transl(-0.5, 0, 0);
                    model = model.mul(new Mat4RotZ(angle));
                    model = model.mul(new Mat4Transl(0.5, 0, 0));

                    for (Solid s : selectable){
                        s.setModel(model);
                    }
                }

                if(e.getKeyCode() == KeyEvent.VK_A)
                    camera = camera.left(0.5);
                if(e.getKeyCode() == KeyEvent.VK_D)
                    camera = camera.right(0.5);
                if(e.getKeyCode() == KeyEvent.VK_W)
                    camera = camera.up(0.5);
                if(e.getKeyCode() == KeyEvent.VK_S)
                    camera = camera.down(0.5);


                renderer.setView(camera.getViewMatrix());
                drawScene();
            }
        });
    }

    private void drawScene() {
        panel.getRaster().clear();

        for (Solid s : solids){
            renderer.render(s);
        }

        panel.repaint();
    }
}
