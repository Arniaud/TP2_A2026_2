package ca.qc.bdeb.sim.tp2_a2026;

import javafx.animation.AnimationTimer;
import javafx.geometry.Point2D;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.input.KeyCode;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Random;
import java.util.Set;

public class Jeu {
public static final int Largeur = 900;
    public static final double LargeurNiveau= Largeur*8;
public static final int Hauteur = 520;
private AnimationTimer timer;
private long dernierTemps;
private final Set<KeyCode> touches = new HashSet<>();
private  Baril baril;
private final Runnable retourAcceuil;
private Canvas canvas;
private int niveau =1;
private String typeProjectile = "Etoile";
private  Gontrand gontrand;
private final Camera camera = new Camera();
private double niveauTemps;
private double poissonTemps;
private double tirTemps;
private double debutNiveauTemps = 4;
private Decor decor;
private Color fond = Color.DARKBLUE;
private final Random hasard = new Random();
private final ArrayList<Poisson> poissons = new ArrayList<>();
private final ArrayList<ObjetProjectile> projectiles = new ArrayList<>();
private  boolean pause;
private boolean debugProg;
private boolean debugChamp;
private boolean fin;
private double tempsfin;
private double tempsNiveau;
private double tempsPoissons;
private double tempsTir;
private boolean debug;
private GraphicsContext gc;

   public Jeu(Runnable retourAcceuil) {
       this.retourAcceuil = retourAcceuil;
   }
    public void setCanvas(Canvas canvas) {
        this.canvas = canvas;
        this.gc = canvas.getGraphicsContext2D();
    }
   public void commencer(){
       nouveauNiveau(true);
       timer = new AnimationTimer() {
           @Override
           public void handle(long l) {
               if (dernierTemps ==0) dernierTemps = l;
               double dt = (l - dernierTemps) / 1000000000.0;

               if (dt > 0.05) {
                   dt = 0.05;
               }

               dernierTemps = l;
               miseAJour(dt);
               dessiner();

           }
       };
       timer.start();
   }
 private void nouveauNiveau(boolean nouvellePartie) {
     if (nouvellePartie) {
         niveau = 1;
         typeProjectile = "Etoile";
     }
     gontrand = new Gontrand();
     camera.reinitialiser();
     niveauTemps = 0;
     poissonTemps =0;
     tirTemps = 0;
     debutNiveauTemps = 4;
     decor = new Decor();
     baril = new Baril(900+hasard.nextDouble()*(Largeur-1800),Hauteur);
     //je ne savais pas comment faire mais tu px changer au pire
     fond = Color.hsb(190+hasard.nextDouble()*80, .84, 1.0);
 }





    public void touchePressee(KeyCode code) {
        if (code == KeyCode.ESCAPE) {
            arreter();
            retourAcceuil.run();
            return;
        }

        if (code == KeyCode.P) {
            if (!touches.contains(KeyCode.P)) {
                pause = !pause;
            }
        }

        if (code == KeyCode.D) {
            debugProg = !debugProg;
        }

        if (code == KeyCode.F) {
            debugChamp = !debugChamp;
        }

        if (code == KeyCode.Q) {
            typeProjectile = "Etoile";
        }

        if (code == KeyCode.W) {
            typeProjectile = "Hippo";
        }

        if (code == KeyCode.E) {
            typeProjectile = "Sardine";
        }

        if (code == KeyCode.R) {
            gontrand.redonnerVie();
        }

        if (code == KeyCode.T) {
            niveau++;
            nouveauNiveau(false);
        }

        touches.add(code);
    }




 /*public void touchePressee(KeyCode code) {
     if (code == KeyCode.ESCAPE) {
         arreter();
         retourAcceuil.run();
         return;
     }
     if (code == KeyCode.P) {
         if (!touches.contains(KeyCode.P)) {
             pause = !pause;
         }
         if (code == KeyCode.D) {
             debugProg = !debugProg;
         }
         if (code == KeyCode.F) {
             debugChamp = !debugChamp;
         }
         if (code == KeyCode.Q) {
             typeProjectile = "Etoile";
         }
         if (code == KeyCode.W) {
             typeProjectile = "Hippo";
         }
         if (code == KeyCode.E) {
             typeProjectile = "Sardine";
         }
         if (code == KeyCode.R) {
             gontrand.redonnerVie();
             // g besoin de la classe gontrand completer svp
         }
         if (code == KeyCode.T) {
             niveau++;
             nouveauNiveau(false);

         }
     }
     touches.add(code);
 }

*/



public void letGoTouche (KeyCode code) {
       touches.remove(code);
}
   public void arreter(){
       if (timer !=null) {
           timer.stop();
       }
   }
private void miseAJour(double dt) {
    if (pause) return;
    if (fin) {
        tempsfin += dt;
        if (tempsfin >= 3) {
            arreter();
            retourAcceuil.run();
        }
        return;
    }
    tempsNiveau += dt;

    if (debutNiveauTemps > 0) {
        debutNiveauTemps -= dt;
    } else {
        tempsPoissons += dt;

        double intervalle = 0.75 + 1.0 / niveau;

        if (tempsPoissons >= intervalle) {
            tempsPoissons -= intervalle;
            creerGroupe();
        }
    }
    boolean gauche = touches.contains(KeyCode.LEFT), droite = touches.contains(KeyCode.RIGHT);
    boolean haut = touches.contains(KeyCode.UP), bas = touches.contains(KeyCode.DOWN);


        gontrand.appliquerTouches(gauche, droite, haut, bas, dt);
        gontrand.update(dt, LargeurNiveau, Hauteur, camera.getX());

    if (gontrand.getX() + gontrand.largeur >= LargeurNiveau) {
        niveau = niveau+1;
        nouveauNiveau(false);
        return;
    }

        camera.mettreAjour(gontrand.getX(), Largeur, LargeurNiveau);


    baril.update(tempsNiveau,Hauteur);
    if(tempsTir >0 ){
        tempsTir -= dt;
    }
    if (touches.contains(KeyCode.SPACE)&& tempsTir<= 0 && debutNiveauTemps <= 0){
        tirer();
        tempsTir =0.5;
    }
for (Poisson p : poissons) p.rafraichir(dt,Hauteur);
for (ObjetProjectile op : projectiles) {
    op.rafraichir(dt, this);
}


    for (int i = projectiles.size() - 1; i >= 0; i--) {
        ObjetProjectile op = projectiles.get(i);

        for (int j = poissons.size() - 1; j >= 0; j--) {
            Poisson p = poissons.get(j);

            if (op.boiteGestionCollision().intersects(p.boiteGestionCollision())) {
                poissons.remove(j);


                if (!(op instanceof BoiteDeSardines)) {
                    projectiles.remove(i);
                }

                break;
            }
        }
    }



    for (int i = poissons.size() - 1; i >= 0; i--) {
        Poisson p = poissons.get(i);
//faut completer gontrand mais classe
        if (p.getX() + 150 < camera.getX()) {
            poissons.remove(i);
        } else if (p.boiteGestionCollision().intersects(gontrand.boiteGestionCollision())) {
            if (gontrand.frappePoisson()) {
                poissons.remove(i);
            }
        }
    }


    if (gontrand.getVie() <= 0) {
        fin = true;
        tempsfin = 0;
        return;
    }

    // je vais terminer  cette methode tqt mais fait champ elec si tu px et debug si tu px sinon on fait debug a la fin
}





private void creerGroupe(){
       int n=1+hasard.nextInt(5);
       for (int i = 0; i<n; i++){
           double y = 30+hasard.nextDouble()*(Hauteur-160);
           poissons.add(new Poisson(camera.getX()+Largeur+hasard.nextInt(100),y,niveau));
       }
}
private void tirer(){
       double x = gontrand.xcentre(), y =gontrand.ycentre();
       switch(typeProjectile) {
           case "Hippo" -> TrioHippo.ajouter(projectiles, x, y);
           case "Sardine" -> projectiles.add(new BoiteDeSardines(x, y));
           default -> projectiles.add(new EtoileMer(x, y));
       }
       }
       private void dessiner(){
      gc.setFill(fond);
      gc.fillRect(0,0,Largeur,Hauteur);
       baril.redessiner(gc,camera.getX());
       decor.Dessin(gc,camera.getX());
       for(Poisson p : poissons){
           p.redessiner(gc,camera.getX());
       }
       for(ObjetProjectile op : projectiles ){
           op.redessiner(gc,camera.getX());
       }
       gontrand.redessiner(gc,camera.getX());
       interfaceDessin();
       if (debugChamp){
           champDessin();
       }
       if (debug){
           dessinerDebug();
       }
       if (debutNiveauTemps>0){
           gc.setFill(Color.WHITE);
           gc.setFont(Font.font("Arial", FontWeight.BOLD,38));
           gc.fillText("Niveau"+niveau,Largeur/2-115,Hauteur/2);
       }
       if(pause){
           gc.setFill(Color.rgb(0,0,0,.55)); gc.fillRect(0,0,Largeur,Hauteur);
           gc.setFill(Color.WHITE); gc.setFont(Font.font("Arial",FontWeight.BOLD,54));
           gc.fillText("PAUSE", Largeur/2.0-90, Hauteur/2.0);
       }
           if(fin) {
               gc.setFill(Color.rgb(0,0,0,.35)); gc.fillRect(0,0,Largeur,Hauteur);
               gc.setFill(Color.DARKRED); gc.setFont(Font.font("Arial",FontWeight.BOLD,48));
               gc.fillText("FIN DE PARTIE", Largeur/2.0-175, Hauteur/2.0);
           }
       }

       public Point2D champElec(Point2D position) {
           Point2D total = Point2D.ZERO;
           for (Poisson p : poissons) {
               Point2D delta = position.subtract(p.xcentre(), p.ycentre());
               double distance = Math.max(1, delta.magnitude());
               Point2D direction = delta.normalize();
               direction = direction.multiply(-1);
               double k = 8990000000.0;
               double charge = 900;
               double module = k * charge / (distance * distance);
               Point2D champ = direction.multiply(module);
               total = total.add(champ);
           }
           return total;
       }
private void interfaceDessin(){
       gc.setStroke(Color.WHITE);
       gc.setLineWidth(2);
       gc.strokeRect(20,20,150,18);
       gc.setFill(Color.WHITE);
       gc.fillRect(20,20,150*gontrand.getVie()/4,18);
       gc.setFill(Color.WHITE);
       gc.setFont(Font.font(14));
       gc.fillText("Projectile : "+typeProjectile,20,58);
}
private  void champDessin(){
       gc.setStroke(Color.YELLOW);
       for(double x=camera.getX(); x<camera.getX()+Largeur;x+=50){
           for(double y=0;y<Hauteur;y+=50){
Point2D monde = new Point2D(x,y);
Point2D ecran = new Point2D(x-camera.getX(),y);
Point2D champ=champElec(monde);
UtilitairesDessins.dessinerVecteurForce(ecran,champ,gc);
           }
       }
       for(ObjetProjectile op : projectiles){
           if (op instanceof BoiteDeSardines){
Point2D a = champElec(new Point2D(op.xcentre(),op.ycentre())).multiply(900);
UtilitairesDessins.dessinerVecteurForce(new Point2D(op.xcentre()-camera.getX(),op.ycentre()),a,gc);
           }
       }
}
    private void dessinerDebug() {
        gc.setStroke(Color.YELLOW); gc.setLineWidth(1);
        gc.strokeLine(Largeur*.2,0,Largeur*.2,Hauteur);
        for(Poisson p:poissons) gc.strokeRect(p.getX()-camera.getX(),p.getY(),p.largeur,p.hauteur);
        for(ObjetProjectile op:projectiles) gc.strokeRect(op.getX()-camera.getX(),op.getY(),op.largeur,op.hauteur);
        gc.strokeRect(gontrand.getX()-camera.getX(),gontrand.getY(),gontrand.largeur,gontrand.hauteur);
        gc.setFill(Color.YELLOW); gc.fillText("Poissons: "+poissons.size()+" | Projectiles: "+projectiles.size(),20,82);
        gc.fillText(String.format("Progression: %.1f%%",100*gontrand.getX()/LargeurNiveau),20,100);
    }
// aussi on a tellemtn de warning faudrait regarder ca mais le code fonction ;)
}

