package ca.qc.bdeb.sim.tp2_a2026;

import javafx.geometry.Point2D;

public class BoiteDeSardines extends ObjetProjectile{

    private double charge = 500;

    public BoiteDeSardines(double x , double y){
        super(x-18, y-15, 35, 30, "sardines.png");
    }

    @Override
    public void rafraichir(double dt, Jeu jeu) {
        tempsCreation = tempsCreation + dt;

        Point2D champs = jeu.champElec(new Point2D(xcentre(), ycentre()));
        Point2D acceleration = champs.multiply((charge));

        vx = vx + acceleration.getX();
        vy = vy + acceleration.getY();

        Point2D vitesse = new Point2D(vx,vy);
        if (Math.sqrt(vx * vx + vy * vy) > 400)
            vitesse = vitesse.normalize().multiply(400);
        vx = vitesse.getX();
        vy = vitesse.getY();
        deplacer(dt);

        // gerstion out of frame

        if (y<0){
            y=0;
            vy = Math.abs(vy);
        }
        if(y+hauteur>Jeu.Hauteur){
            y=Jeu.Hauteur-hauteur;
            vy = -Math.abs(vy);
        }






    }
}
