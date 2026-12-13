package solid;

import transforms.Point3D;

public class Ball extends Solid {
    public Ball(double radius, int stacks, int slices) {
        //vrcholy rovnoběžek a poledníků
        for (int i = 0; i <= stacks; i++) {
            double theta = -Math.PI / 2.0 + Math.PI * i / stacks; // od -90° do +90°, od pólu k pólu
            double cosTheta = Math.cos(theta);
            double sinTheta = Math.sin(theta);

            for (int j = 0; j < slices; j++) {
                double phi = 2 * Math.PI * j / slices; // od 0° do 360°, kruh kolem Z
                double x = radius * cosTheta * Math.cos(phi);
                double y = radius * cosTheta * Math.sin(phi);
                double z = radius * sinTheta;
                vb.add(new Point3D(x, y, z));
            }
        }

        //spojení sousedních bodů
        for (int i = 0; i < stacks; i++) {
            for (int j = 0; j < slices; j++) {
                int current = i * slices + j;
                int nextSlice = i * slices + (j + 1) % slices;
                int above = (i + 1) * slices + j;

                //rovnoběžka
                ib.add(current);
                ib.add(nextSlice);

                //poledník
                ib.add(current);
                ib.add(above);
            }
        }
    }
}