import java.awt.*;
import java.awt.geom.*;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;
import java.io.File;

/**
 * Gera arte original provisória do Kai vs Multiverse sem bibliotecas externas.
 * Execute na raiz: java tools/GenerateGameArt.java
 */
public class GenerateGameArt {
  static final int W=1920,H=1080;
  static Graphics2D g;
  static void setup(BufferedImage im) {
    g=im.createGraphics(); g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
    g.setRenderingHint(RenderingHints.KEY_RENDERING,RenderingHints.VALUE_RENDER_QUALITY);
  }
  static void bg(Color a,Color b) {
    g.setPaint(new GradientPaint(0,0,a,0,H,b)); g.fillRect(0,0,W,H);
  }
  static void poly(Color c,int... p) {
    int n=p.length/2; int[] x=new int[n],y=new int[n];
    for(int i=0;i<n;i++){x[i]=p[i*2];y[i]=p[i*2+1];}
    g.setColor(c);g.fillPolygon(x,y,n);
  }
  static void glow(int x,int y,int r,Color c) {
    for(int i=8;i>=1;i--){float a=.035f+i*.009f;g.setColor(new Color(c.getRed(),c.getGreen(),c.getBlue(),Math.min(255,(int)(a*255))));g.fillOval(x-r*i/4,y-r*i/4,r*i/2,r*i/2);}
    g.setColor(c);g.fillOval(x-r/2,y-r/2,r,r);
  }
  static void stars(int n,Color c) {
    g.setColor(c); for(int i=0;i<n;i++){int x=(i*7919+137)%W,y=(i*3571+83)%H,r=2+(i%4);g.fillRect(x,y,r,r);}
  }
  static void fighter(int x,int y,double scale,Color body,Color hair,Color eyes,boolean cape) {
    AffineTransform old=g.getTransform();g.translate(x,y);g.scale(scale,scale);
    g.setColor(new Color(0,0,0,150));g.fillOval(-95,260,190,28);
    g.setColor(body);g.fillRoundRect(-62,80,124,170,28,28);g.fillRoundRect(-104,105,48,135,20,20);g.fillRoundRect(56,105,48,135,20,20);
    g.fillRoundRect(-58,220,48,105,18,18);g.fillRoundRect(10,220,48,105,18,18);
    if(cape){g.setColor(new Color(30,100,120));poly(g.getColor(),-52,100,-125,260,-75,245,-10,115);}
    g.setColor(new Color(238,190,145));g.fillOval(-70,-35,140,145);
    g.setColor(hair);poly(hair,-76,28,-80,-35,-40,-80,-8,-65,25,-88,70,-45,73,30,42,5,18,25,-8,4,-42,35);
    g.setColor(eyes);g.fillOval(-39,25,19,10);g.fillOval(20,25,19,10);
    g.setColor(new Color(35,20,25));g.setStroke(new BasicStroke(7));g.drawArc(-20,50,42,25,200,140);
    g.setTransform(old);
  }
  static void write(BufferedImage im,String name)throws Exception {
    File f=new File("src/main/assets/"+name);
    f.getParentFile().mkdirs();
    if(f.exists()) {
      System.out.println("mantido: "+f.getPath());
      return;
    }
    ImageIO.write(im,"png",f);
    System.out.println("gerado: "+f.getPath());
  }
  static BufferedImage scene(String kind)throws Exception {
    BufferedImage im=new BufferedImage(W,H,BufferedImage.TYPE_INT_ARGB);setup(im);
    switch(kind){
      case "cut_abertura":
        bg(new Color(5,8,28),new Color(18,13,48));stars(260,new Color(150,160,255));
        for(int i=0;i<9;i++){int x=180+i*195,y=210+(i%3)*95,r=48+(i%4)*16;glow(x,y,r,new Color(75+i*12,90+i*8,180+i*7));g.setColor(new Color(235,190,105,180));g.setStroke(new BasicStroke(4));g.drawOval(x-r-10,y-r-10,2*r+20,2*r+20);}
        g.setColor(new Color(10,12,30));g.fillOval(260,530,1400,700);g.setColor(new Color(191,147,70));g.setStroke(new BasicStroke(16));g.drawArc(300,500,1320,520,0,180);
        poly(new Color(28,30,52),0,930,330,680,620,900,960,640,1300,900,1610,670,1920,920,1920,1080,0,1080);
        for(int i=0;i<6;i++)fighter(450+i*205,800,.28,new Color(15,17,28),new Color(5,5,10),new Color(210,190,120),false);
        break;
      case "cut_destruicao":
        bg(new Color(18,5,24),new Color(3,3,12));stars(150,new Color(150,65,110));
        glow(1000,390,300,new Color(140,30,65));g.setColor(new Color(10,7,20));g.fillOval(760,170,500,500);
        for(int i=0;i<24;i++){double a=i*Math.PI/12;int x=1000+(int)(Math.cos(a)*300),y=420+(int)(Math.sin(a)*250);poly(new Color(190,45+(i%3)*20,100,220),x,y,x+(int)(Math.cos(a)*180),y+(int)(Math.sin(a)*180),x+35,y+20);}
        g.setColor(new Color(17,13,25));for(int i=0;i<24;i++){int x=i*85;g.fillRect(x,760-(i%5)*34,65,320);g.fillRect(x+15,720-(i%5)*34,12,20);g.fillRect(x+40,690-(i%5)*34,10,25);}
        break;
      case "cut_revelacao":
        bg(new Color(8,8,27),new Color(28,8,35));glow(960,420,360,new Color(190,145,65));
        g.setColor(new Color(40,45,85));g.fillRect(0,850,W,230);
        for(int x=0;x<W;x+=170)poly(new Color(110,85,145,130),x,850,x+85,780,x+170,850);
        fighter(650,570,1.0,new Color(25,75,175),new Color(90,48,30),new Color(255,215,70),false);
        fighter(1270,570,1.0,new Color(15,14,25),new Color(8,7,16),new Color(230,180,60),false);
        g.setColor(new Color(255,210,100));g.setStroke(new BasicStroke(8));g.drawLine(960,850,960,1080);
        break;
      case "cut_final":
        bg(new Color(40,24,48),new Color(12,30,48));glow(1450,400,210,new Color(255,190,100));stars(200,new Color(245,220,170));
        for(int i=0;i<7;i++){int x=180+i*250,y=220+(i%3)*65;glow(x,y,36,new Color(95+i*15,125+i*12,220));}
        poly(new Color(20,32,42),0,850,300,710,600,850,930,680,1240,850,1600,700,1920,840,1920,1080,0,1080);
        fighter(960,650,.8,new Color(25,85,190),new Color(100,55,32),new Color(255,220,75),false);
        break;
      default:
        bg(new Color(6,4,18),new Color(22,5,25));glow(1450,270,280,new Color(165,18,48));
        for(int i=0;i<30;i++){int x=i*72;int h=150+(i*97)%370;poly(new Color(5,4,13),x,760,x+35,760-h,x+70,760);}
        for(int i=0;i<10;i++){int x=i*220+30;g.setColor(new Color(15,8,19));g.setStroke(new BasicStroke(18));g.drawLine(x,790,x-40,500);g.drawLine(x-20,650,x-100,570);g.drawLine(x-30,600,x+45,530);}
        for(int i=0;i<9;i++){g.setColor(new Color(115,25,55,25));g.fillOval(i*260-100,500+(i%3)*75,420,100);}
        g.setColor(new Color(14,8,21));g.fillRect(0,820,W,260);
        g.setColor(new Color(85,15,42));g.fillRect(0,815,W,7);
    }
    g.dispose();return im;
  }
  static void portrait(String name,int seed)throws Exception{
    BufferedImage im=new BufferedImage(1024,1024,BufferedImage.TYPE_INT_ARGB);setup(im);
    bg(new Color(245,245,245),new Color(225,228,235));
    Color[] hair={new Color(100,57,35),new Color(65,62,58),new Color(185,175,205),new Color(25,25,35),new Color(45,35,90),new Color(65,40,75),new Color(12,12,20),new Color(8,7,15)};
    Color[] coat={new Color(30,80,175),new Color(70,70,65),new Color(170,175,190),new Color(25,24,34),new Color(170,160,190),new Color(45,35,55),new Color(20,20,28),new Color(25,20,38)};
    Color h=hair[seed],b=coat[seed];
    g.setColor(b);g.fillRoundRect(230,590,570,520,180,180);
    g.setColor(new Color(238,190,155));g.fillRoundRect(340,250,345,430,150,150);
    g.setColor(h);for(int i=0;i<11;i++){int x=300+i*38;poly(h,x,390,x-35,230+(i%3)*25,x+15,120+(i%4)*18,x+55,240,x+45,390);}
    g.setColor(new Color(30,25,35));g.fillOval(410,440,48,22);g.fillOval(570,440,48,22);
    g.setColor(seed==0?new Color(245,190,25):new Color(125,85,220));g.fillOval(425,445,22,12);g.fillOval(585,445,22,12);
    g.setColor(new Color(95,45,45));g.setStroke(new BasicStroke(8));g.drawArc(465,500,95,55,195,150);
    g.setColor(new Color(255,255,255,120));g.setStroke(new BasicStroke(6));g.drawRoundRect(230,590,570,520,180,180);
    g.dispose();write(im,"portrait_"+name+".png");
  }
  public static void main(String[] args)throws Exception{
    String[] scenes={"cut_abertura","cut_destruicao","cut_revelacao","cut_final"};
    for(String s:scenes)write(scene(s),s+".png");
    write(scene("arena_sombrias"),"arena_sombrias.png");
    // Arte de capa: área superior reservada para o título.
    BufferedImage title=new BufferedImage(W,H,BufferedImage.TYPE_INT_ARGB);setup(title);bg(new Color(5,7,22),new Color(25,9,36));stars(180,new Color(130,145,220));
    glow(1450,300,260,new Color(170,120,45));fighter(960,590,1.05,new Color(25,80,185),new Color(100,55,32),new Color(255,220,65),false);
    for(int i=0;i<5;i++)fighter(250+i*350,700,.45,new Color(25+i*10,35,65+i*15),new Color(10,10,20),new Color(80,210,230),i==2);
    g.dispose();write(title,"title.png");
    String[] names={"kai","rusty","lyra","volt","xerr","kaiame","zenith","sombrio2"};
    for(int i=0;i<names.length;i++)portrait(names[i],i);
  }
}
