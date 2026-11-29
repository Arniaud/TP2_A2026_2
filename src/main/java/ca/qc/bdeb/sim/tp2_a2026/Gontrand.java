package ca.qc.bdeb.sim.tp2_a2026;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;

public class Gontrand extends Entite {
    private double vx;
    private double vy;
    private double ax;
    private double ay;
    private boolean avance = false;
    private double invulnerable = 0;
    private double flashTemps = 0;
    private boolean flash = false;
    private int vie = 4;

    public Gontrand() {
        super(0, 215, 102, 90, "gontrand,png");
    }

    public void appliquerTouches(boolean gauche, boolean droite, boolean haut, boolean bas, double dt) {
        if (droite) {
            ax = 1000;
        } else if (gauche) {
            ax = -1000;
        } else if (vx == 0) {
            ax = 0;
        } else {
            ax = -Math.signum(vx) * 1000;
        }
        if (bas) {
            ay = 1000;
        } else if (haut) {
            ay = -1000;
        } else if (vy == 0) {
            ay = 0;
        } else {
            ay = -Math.signum(vy) * 1000;
        }
        vx += ax * dt;
        vy += ay * dt;
        vx = Math.max(-300, Math.min(300, vx));
        vy = Math.max(-300, Math.min(300, vy));
        if (!gauche && !droite && Math.abs(vx) < 1000 * dt) {
            vx = 0;
        }
        if (!haut && !bas && Math.abs(vy) < 1000 * dt) {
            vy = 0;
        }
        avance = gauche || droite || haut || bas;
    }

    public void update(double dt, double largeurNiv, double hauteur, double xcamera) {
        x += vx * dt;
        y += vy * dt;
        x = Math.max(xcamera, Math.min(largeurNiv - largeur, x));
        y = Math.max(0, Math.min(hauteur - this.hauteur, y));
        if (invulnerable > 0) {
            invulnerable -= dt;
            flashTemps += dt;
            flash = ((int) (flashTemps / 0.25)) % 2 == 1;
        } else {
            flash = false;
            flashTemps = 0;
        }
    }

    public boolean frappePoisson() {
        if (invulnerable > 0 || vie <= 0) {
            return false;
        }
            vie--;
            invulnerable = 2;
            flashTemps = 0;
            return true;
        }
        public void redonnerVie () {
            vie = 4;
        }
        public int getVie () {
            return vie;
        }
        public double getVx () {
            return vx;
        }
        public double getVy () {
            return vy;
        }
        public void setPositionProjectile ( double px, double py){
        }
        @Override public void redessiner (GraphicsContext gc,double xcamera){
            if (flash) {
                return;
            }
            Image image;
            if (invulnerable > 0) {
                image = ImageJeu.chargement("gontrand-outch.png");
            } else if (avance) {
                image = ImageJeu.chargement("gontrand-avant.png");
            } else {
                image = ImageJeu.chargement("gontrand.png");
            }
            if (image != null) {
                gc.drawImage(image, x - xcamera, y, largeur, hauteur);
            } else {
                gc.setFill(Color.ORANGE);
                gc.fillRect(x - xcamera, y, largeur, hauteur);
            }
        }
    }
    //temporaire juste pour coder classe jeu mais quand meme a completer
