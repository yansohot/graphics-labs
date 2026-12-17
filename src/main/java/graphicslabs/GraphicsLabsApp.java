package graphicslabs;

import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.*;
import java.util.List;

/** Учебное приложение к лабораторным работам 1–4 по компьютерной графике. */
public final class GraphicsLabsApp extends JFrame {
    private static final Color INK = new Color(30, 41, 59);
    private static final Color BLUE = new Color(37, 99, 235);
    private static final Color PALE = new Color(241, 245, 249);
    public GraphicsLabsApp() {
        super("Компьютерная графика — лабораторные 1–4");
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1050, 760));
        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("1 · Цветовые модели", new ColorPanel());
        tabs.addTab("2 · Обработка изображений", new ImagePanel());
        tabs.addTab("3 · Растровые алгоритмы", new RasterPanel());
        tabs.addTab("4 · Отсечение", new ClippingPanel());
        setContentPane(tabs);
        setLocationRelativeTo(null);
    }
    private static JPanel page(String title, String subtitle) {
        JPanel p = new JPanel(new BorderLayout(12, 12)); p.setBorder(new EmptyBorder(16,16,16,16)); p.setBackground(Color.WHITE);
        JPanel head = new JPanel(); head.setLayout(new BoxLayout(head, BoxLayout.Y_AXIS)); head.setOpaque(false);
        JLabel t = new JLabel(title); t.setFont(new Font("Segoe UI", Font.BOLD, 22)); t.setForeground(INK);
        JLabel s = new JLabel(subtitle); s.setFont(new Font("Segoe UI", Font.PLAIN, 13)); s.setForeground(new Color(100,116,139));
        head.add(t); head.add(Box.createVerticalStrut(4)); head.add(s); p.add(head, BorderLayout.NORTH); return p;
    }
    private static JLabel label(String s) { JLabel l=new JLabel(s); l.setFont(new Font("Segoe UI",Font.PLAIN,13)); return l; }
    private static JButton button(String s) { JButton b=new JButton(s); b.setFocusPainted(false); b.setBackground(BLUE); b.setForeground(Color.WHITE); b.setFont(new Font("Segoe UI",Font.BOLD,13)); return b; }
    private static JTextField field(String s, int n) { JTextField f=new JTextField(s,n); f.setFont(new Font("Consolas",Font.PLAIN,13)); return f; }
    private static double number(JTextField f, double min, double max) { double v=Double.parseDouble(f.getText().trim()); if(v<min||v>max) throw new IllegalArgumentException("Введите число от "+min+" до "+max); return v; }
    private static int clamp(int v) { return Math.max(0,Math.min(255,v)); }

    // Лабораторная 1, вариант 1: RGB — CMYK — HLS; преобразования для стандартного sRGB.
    static final class ColorPanel extends JPanel {
        final JTextField[] rgb={field("80",5),field("145",5),field("230",5)}, cmyk={field("65",5),field("37",5),field("0",5),field("10",5)}, hsv={field("213",5),field("65",5),field("90",5)};
        final JSlider[] rs={new JSlider(0,255,80),new JSlider(0,255,145),new JSlider(0,255,230)};
        final JSlider[] cmykSliders={new JSlider(0,100,65),new JSlider(0,100,37),new JSlider(0,100,0),new JSlider(0,100,10)}, hlsSliders={new JSlider(0,360,213),new JSlider(0,100,65),new JSlider(0,100,90)};
        final JLabel preview=new JLabel("Текущий цвет",SwingConstants.CENTER); boolean updating;
        ColorPanel(){setLayout(new BorderLayout());setBorder(new EmptyBorder(16,16,16,16));setBackground(Color.WHITE);
            JLabel title=new JLabel("Цветовые модели RGB, CMYK и HLS — вариант 1"); title.setFont(new Font("Segoe UI",Font.BOLD,22));add(title,BorderLayout.NORTH);
            JPanel body=new JPanel(new GridLayout(1,3,14,0)); body.setOpaque(false);
            body.add(modelCard("RGB · 0–255",rgb,0)); body.add(modelCard("CMYK · 0–100 %",cmyk,1)); body.add(modelCard("HLS · H: 0–360°, L/S: 0–100 %",hsv,2));
            JPanel west=new JPanel(new BorderLayout(0,10));west.setOpaque(false);preview.setPreferredSize(new Dimension(180,130));preview.setOpaque(true);preview.setBackground(new Color(80,145,230));preview.setForeground(Color.WHITE);preview.setFont(new Font("Segoe UI",Font.BOLD,15));west.add(preview,BorderLayout.NORTH);
            JButton pick=button("Выбрать цвет из палитры");pick.addActionListener(e->{Color c=JColorChooser.showDialog(this,"Выберите цвет",readRgb());if(c!=null)syncFromRgb(c.getRed(),c.getGreen(),c.getBlue());});west.add(pick,BorderLayout.CENTER);
            JPanel wrap=new JPanel(new BorderLayout(16,12));wrap.setOpaque(false);wrap.add(west,BorderLayout.WEST);wrap.add(body,BorderLayout.CENTER);add(wrap,BorderLayout.CENTER);
            JPanel sliders=new JPanel(new GridLayout(3,2,6,2));sliders.setOpaque(false);String[] names={"Красный","Зелёный","Синий"};for(int i=0;i<3;i++){final int k=i;sliders.add(label(names[i]));sliders.add(rs[i]);rs[i].addChangeListener(e->{if(!updating){rgb[k].setText(String.valueOf(rs[k].getValue())); updateFromRgbFields();}});}add(sliders,BorderLayout.SOUTH);updateFromRgbFields(); }
        JPanel modelCard(String name,JTextField[] fs,int model){JPanel p=new JPanel();p.setOpaque(true);p.setBackground(PALE);p.setBorder(new EmptyBorder(14,14,14,14));p.setLayout(new BoxLayout(p,BoxLayout.Y_AXIS));JLabel h=label(name);h.setFont(new Font("Segoe UI",Font.BOLD,15));p.add(h);p.add(Box.createVerticalStrut(14));String[] n=model==0?new String[]{"R","G","B"}:model==1?new String[]{"C","M","Y","K"}:new String[]{"H","L","S"};for(int i=0;i<fs.length;i++){final int ix=i;JLabel componentLabel=label(n[i]);p.add(componentLabel);p.add(fs[i]);if(model==1){JSlider sl=cmykSliders[i];p.add(sl);sl.addChangeListener(e->{if(!updating){fs[ix].setText(String.valueOf(sl.getValue()));updateModel(model);}});}else if(model==2){JSlider sl=hlsSliders[i];p.add(sl);sl.addChangeListener(e->{if(!updating){fs[ix].setText(String.valueOf(sl.getValue()));updateModel(model);}});}p.add(Box.createVerticalStrut(8));fs[i].addActionListener(e->updateModel(model));}JButton apply=button("Применить значения");apply.addActionListener(e->updateModel(model));p.add(apply);return p;}
        void updateModel(int m){try{if(m==0)updateFromRgbFields();else if(m==1){double c=number(cmyk[0],0,100)/100,mv=number(cmyk[1],0,100)/100,y=number(cmyk[2],0,100)/100,k=number(cmyk[3],0,100)/100;syncFromRgb((int)(255*(1-c)*(1-k)),(int)(255*(1-mv)*(1-k)),(int)(255*(1-y)*(1-k)));}else{double h=number(hsv[0],0,360),l=number(hsv[1],0,100)/100.0,s=number(hsv[2],0,100)/100.0;int[] q=hlsToRgb(h,l,s);syncFromRgb(q[0],q[1],q[2]);}}catch(Exception ex){JOptionPane.showMessageDialog(this,ex.getMessage(),"Проверьте значения",JOptionPane.WARNING_MESSAGE);}}
        Color readRgb(){return new Color((int)number(rgb[0],0,255),(int)number(rgb[1],0,255),(int)number(rgb[2],0,255));}
        void updateFromRgbFields(){try{Color c=readRgb();syncFromRgb(c.getRed(),c.getGreen(),c.getBlue());}catch(Exception ex){}}
        void syncFromRgb(int r,int g,int b){r=clamp(r);g=clamp(g);b=clamp(b);updating=true;try{rgb[0].setText(""+r);rgb[1].setText(""+g);rgb[2].setText(""+b);rs[0].setValue(r);rs[1].setValue(g);rs[2].setValue(b);double rn=r/255.0,gn=g/255.0,bn=b/255.0,max=Math.max(rn,Math.max(gn,bn)),min=Math.min(rn,Math.min(gn,bn)),d=max-min,k=1-max,c=k==1?0:(1-rn-k)/(1-k),m=k==1?0:(1-gn-k)/(1-k),y=k==1?0:(1-bn-k)/(1-k);double h=Color.RGBtoHSB(r,g,b,null)[0]*360,s=max==0?0:d/max;
            cmyk[0].setText(String.format(Locale.US,"%.1f",c*100));cmyk[1].setText(String.format(Locale.US,"%.1f",m*100));cmyk[2].setText(String.format(Locale.US,"%.1f",y*100));cmyk[3].setText(String.format(Locale.US,"%.1f",k*100));for(int i=0;i<4;i++)cmykSliders[i].setValue((int)Math.round(number(cmyk[i],0,100)));hsv[0].setText(String.format(Locale.US,"%.1f",h));double l=(max+min)/2.0,ls=d==0?0:d/(1-Math.abs(2*l-1));hsv[1].setText(String.format(Locale.US,"%.1f",l*100));hsv[2].setText(String.format(Locale.US,"%.1f",ls*100));for(int i=0;i<3;i++)hlsSliders[i].setValue((int)Math.round(number(hsv[i],0,i==0?360:100)));preview.setBackground(new Color(r,g,b));}finally{updating=false;}}
        static int[] hlsToRgb(double h,double l,double s){double c=(1-Math.abs(2*l-1))*s,x=c*(1-Math.abs((h/60.0)%2-1)),m=l-c/2,r1=0,g1=0,b1=0;if(h<60){r1=c;g1=x;}else if(h<120){r1=x;g1=c;}else if(h<180){g1=c;b1=x;}else if(h<240){g1=x;b1=c;}else if(h<300){r1=x;b1=c;}else{r1=c;b1=x;}return new int[]{(int)Math.round((r1+m)*255),(int)Math.round((g1+m)*255),(int)Math.round((b1+m)*255)};}
    }

    // Лабораторная 2, вариант 1: поэлементная обработка и цветовая эквализация гистограммы.
    static final class ImagePanel extends JPanel {
        BufferedImage original=sampleImage(),result; JLabel left=new JLabel(),right=new JLabel(); JComboBox<String> method=new JComboBox<>(new String[]{"Поэлементные операции + линейный контраст","Эквализация гистограммы RGB + контраст","Эквализация яркости HSV + контраст"});
        ImagePanel(){setLayout(new BorderLayout(10,12));setBorder(new EmptyBorder(16,16,16,16));setBackground(Color.WHITE);JPanel head=new JPanel(new BorderLayout());head.setOpaque(false);JLabel h=new JLabel("Обработка цифровых изображений");h.setFont(new Font("Segoe UI",Font.BOLD,22));head.add(h,BorderLayout.NORTH);JLabel sub=label("Загрузите тестовое изображение, выберите метод и сравните исходный и обработанный результат.");head.add(sub,BorderLayout.SOUTH);add(head,BorderLayout.NORTH);
            JPanel controls=new JPanel(new FlowLayout(FlowLayout.LEFT));controls.setOpaque(false);JButton open=button("Открыть изображение");open.addActionListener(e->load());JButton run=button("Обработать");run.addActionListener(e->process());JButton save=button("Сохранить результат");save.addActionListener(e->saveResult());controls.add(open);controls.add(method);controls.add(run);controls.add(save);
            JPanel images=new JPanel(new GridLayout(1,2,12,0));images.setOpaque(false);images.add(imageCard("Исходное",left));images.add(imageCard("Результат",right));JPanel mid=new JPanel(new BorderLayout(0,10));mid.setOpaque(false);mid.add(controls,BorderLayout.NORTH);mid.add(images,BorderLayout.CENTER);add(mid,BorderLayout.CENTER);showImages();}
        JPanel imageCard(String s,JLabel image){JPanel p=new JPanel(new BorderLayout());p.setBackground(PALE);p.setBorder(BorderFactory.createTitledBorder(s));image.setHorizontalAlignment(SwingConstants.CENTER);p.add(new JScrollPane(image));return p;}
        void load(){JFileChooser c=new JFileChooser();if(c.showOpenDialog(this)==JFileChooser.APPROVE_OPTION)try{original=ImageIO.read(c.getSelectedFile());if(original==null)throw new IllegalArgumentException("Формат изображения не поддерживается");result=null;showImages();}catch(Exception ex){JOptionPane.showMessageDialog(this,ex.getMessage());}}
        void process(){result=ImageOps.apply(original,(String)method.getSelectedItem());showImages();}
        void saveResult(){if(result==null){JOptionPane.showMessageDialog(this,"Сначала примените метод обработки.");return;}JFileChooser c=new JFileChooser();c.setSelectedFile(new File("result.png"));if(c.showSaveDialog(this)==JFileChooser.APPROVE_OPTION)try{ImageIO.write(result,"png",c.getSelectedFile());}catch(Exception ex){JOptionPane.showMessageDialog(this,"Не удалось сохранить изображение: "+ex.getMessage());}}
        void showImages(){left.setIcon(new ImageIcon(scale(original,450,520)));right.setIcon(result==null?null:new ImageIcon(scale(result,450,520)));}
        static BufferedImage scale(BufferedImage im,int w,int h){double sc=Math.min((double)w/im.getWidth(),(double)h/im.getHeight());return toBuffered(im.getScaledInstance(Math.max(1,(int)(im.getWidth()*sc)),Math.max(1,(int)(im.getHeight()*sc)),Image.SCALE_SMOOTH));}
        static BufferedImage toBuffered(Image im){BufferedImage b=new BufferedImage(im.getWidth(null),im.getHeight(null),BufferedImage.TYPE_INT_RGB);Graphics2D g=b.createGraphics();g.drawImage(im,0,0,null);g.dispose();return b;}
        static BufferedImage sampleImage(){BufferedImage b=new BufferedImage(520,360,BufferedImage.TYPE_INT_RGB);Graphics2D g=b.createGraphics();g.setPaint(new GradientPaint(0,0,new Color(18,58,98),520,360,new Color(213,226,239)));g.fillRect(0,0,520,360);g.setColor(new Color(230,160,45));g.fillOval(70,55,130,130);g.setColor(new Color(35,125,93));g.fillRect(250,120,170,170);g.setColor(Color.WHITE);g.setFont(new Font("SansSerif",Font.BOLD,25));g.drawString("ТЕСТ",300,210);g.dispose();Random r=new Random(12);for(int i=0;i<2400;i++){int x=r.nextInt(520),y=r.nextInt(360);b.setRGB(x,y,r.nextBoolean()?Color.WHITE.getRGB():Color.BLACK.getRGB());}return b;}
    }
    static final class ImageOps {
        static BufferedImage apply(BufferedImage src,String method){
            BufferedImage out;
            if(method.startsWith("Поэлементные")){out=negative(src);return linearContrast(out);}
            if(method.contains("HSV")){out=equalizeHsvValue(src);return linearContrast(out);}
            out=equalizeRgb(src);return linearContrast(out);
        }
        static BufferedImage negative(BufferedImage src){int w=src.getWidth(),h=src.getHeight();BufferedImage out=new BufferedImage(w,h,BufferedImage.TYPE_INT_RGB);for(int y=0;y<h;y++)for(int x=0;x<w;x++){int c=src.getRGB(x,y),r=255-((c>>16)&255),g=255-((c>>8)&255),b=255-(c&255);out.setRGB(x,y,(r<<16)|(g<<8)|b);}return out;}
        static BufferedImage linearContrast(BufferedImage src){int w=src.getWidth(),h=src.getHeight();int[] lo={255,255,255},hi={0,0,0};for(int y=0;y<h;y++)for(int x=0;x<w;x++){int c=src.getRGB(x,y);for(int k=0;k<3;k++){int v=(c>>(16-8*k))&255;lo[k]=Math.min(lo[k],v);hi[k]=Math.max(hi[k],v);}}BufferedImage out=new BufferedImage(w,h,BufferedImage.TYPE_INT_RGB);for(int y=0;y<h;y++)for(int x=0;x<w;x++){int c=src.getRGB(x,y),v=0;for(int k=0;k<3;k++){int z=(c>>(16-8*k))&255,q=hi[k]==lo[k]?z:(z-lo[k])*255/(hi[k]-lo[k]);v|=clamp(q)<<(16-8*k);}out.setRGB(x,y,v);}return out;}
        static BufferedImage equalizeRgb(BufferedImage src){int w=src.getWidth(),h=src.getHeight(),n=w*h;int[][] hist=new int[3][256];for(int y=0;y<h;y++)for(int x=0;x<w;x++){int c=src.getRGB(x,y);for(int k=0;k<3;k++)hist[k][(c>>(16-8*k))&255]++;}int[][] lut=new int[3][256];for(int k=0;k<3;k++)lut[k]=cdfLut(hist[k],n);BufferedImage out=new BufferedImage(w,h,BufferedImage.TYPE_INT_RGB);for(int y=0;y<h;y++)for(int x=0;x<w;x++){int c=src.getRGB(x,y),v=0;for(int k=0;k<3;k++)v|=lut[k][(c>>(16-8*k))&255]<<(16-8*k);out.setRGB(x,y,v);}return out;}
        static BufferedImage equalizeHsvValue(BufferedImage src){int w=src.getWidth(),h=src.getHeight(),n=w*h;float[][][] hsv=new float[h][w][3];int[] hist=new int[256];for(int y=0;y<h;y++)for(int x=0;x<w;x++){int c=src.getRGB(x,y);float[] v=Color.RGBtoHSB((c>>16)&255,(c>>8)&255,c&255,null);hsv[y][x]=v;hist[Math.min(255,Math.round(v[2]*255))]++;}int[] lut=cdfLut(hist,n);BufferedImage out=new BufferedImage(w,h,BufferedImage.TYPE_INT_RGB);for(int y=0;y<h;y++)for(int x=0;x<w;x++){float[] v=hsv[y][x];int rgb=Color.HSBtoRGB(v[0],v[1],lut[Math.min(255,Math.round(v[2]*255))]/255f);out.setRGB(x,y,rgb&0xFFFFFF);}return out;}
        static int[] cdfLut(int[] hist,int n){int first=0;while(first<hist.length&&hist[first]==0)first++;int[] lut=new int[hist.length];if(first==hist.length)return lut;int cmin=hist[first],cum=0,den=n-cmin;for(int i=0;i<hist.length;i++){cum+=hist[i];lut[i]=den<=0?i:clamp((int)Math.round((cum-cmin)*255.0/den));}return lut;}
    }

    // Лабораторная 3: целочисленный растр, сетка и оценка времени по серии повторов.
    static final class RasterPanel extends JPanel {
        final JComboBox<String> alg=new JComboBox<>(new String[]{"Пошаговый","ЦДА","Брезенхем: отрезок","Брезенхем: окружность"});final JTextField[] f={field("-12",4),field("-8",4),field("18",4),field("13",4)};final DrawCanvas canvas=new DrawCanvas();final JSlider zoom=new JSlider(8,36,18);final JLabel time=label("Время: запустите измерение");
        RasterPanel(){setLayout(new BorderLayout(10,12));setBorder(new EmptyBorder(16,16,16,16));setBackground(Color.WHITE);JPanel top=new JPanel(new FlowLayout(FlowLayout.LEFT));top.setOpaque(false);JLabel title=new JLabel("Базовые растровые алгоритмы");title.setFont(new Font("Segoe UI",Font.BOLD,22));JPanel h=new JPanel(new BorderLayout());h.setOpaque(false);h.add(title,BorderLayout.NORTH);h.add(label("Узел целочисленных координат совпадает с центром ячейки; сетка показывает дискретные пиксели."),BorderLayout.SOUTH);JPanel controls=new JPanel(new FlowLayout(FlowLayout.LEFT));controls.setOpaque(false);controls.add(alg);for(int i=0;i<4;i++){controls.add(label(new String[]{"x₁","y₁","x₂","y₂"}[i]));controls.add(f[i]);}JButton draw=button("Построить");draw.addActionListener(e->draw());JButton bench=button("Измерить время");bench.addActionListener(e->benchmark());controls.add(draw);controls.add(bench);controls.add(label("Масштаб"));controls.add(zoom);zoom.addChangeListener(e->{canvas.scale=zoom.getValue();canvas.repaint();});controls.add(time);add(h,BorderLayout.NORTH);add(controls,BorderLayout.CENTER);add(canvas,BorderLayout.SOUTH);}
        void draw(){try{int[] a=new int[4];for(int i=0;i<4;i++)a[i]=(int)number(f[i],-100,100);canvas.setGeometry(a,(String)alg.getSelectedItem());}catch(Exception ex){JOptionPane.showMessageDialog(this,ex.getMessage());}}
        void benchmark(){String selected=(String)alg.getSelectedItem();boolean circle=selected.contains("окружность");int[] a=circle?new int[]{0,0,40,0}:new int[]{-500,-211,738,493};int repeats=10000;long t=System.nanoTime();for(int i=0;i<repeats;i++)Raster.points(selected,a[0],a[1],a[2],a[3]);long elapsed=System.nanoTime()-t;time.setText(String.format(Locale.US,"10 000 запусков: %.3f мс",elapsed/1e6));}
    }
    static final class Raster {
        static List<Point> points(String alg,int x1,int y1,int x2,int y2){List<Point> out=new ArrayList<>();if(alg.contains("окружность")){int r=(int)Math.round(Math.hypot(x2-x1,y2-y1)),x=0,y=r,d=3-2*r;while(y>=x){int[][] p={{x,y},{y,x},{-x,y},{-y,x},{x,-y},{y,-x},{-x,-y},{-y,-x}};for(int[] q:p)out.add(new Point(x1+q[0],y1+q[1]));x++;if(d>0){y--;d+=4*(x-y)+10;}else d+=4*x+6;}return out;}
            if(alg.equals("Пошаговый")){int n=Math.max(Math.abs(x2-x1),Math.abs(y2-y1));for(int i=0;i<=n;i++){double t=n==0?0:i/(double)n;out.add(new Point((int)Math.round(x1+(x2-x1)*t),(int)Math.round(y1+(y2-y1)*t)));}return out;}
            if(alg.equals("ЦДА")){double dx=x2-x1,dy=y2-y1;int n=(int)Math.max(Math.abs(dx),Math.abs(dy));double x=x1,y=y1;for(int i=0;i<=n;i++){out.add(new Point((int)Math.round(x),(int)Math.round(y)));x+=n==0?0:dx/n;y+=n==0?0:dy/n;}return out;}
            int dx=Math.abs(x2-x1),sx=x1<x2?1:-1,dy=-Math.abs(y2-y1),sy=y1<y2?1:-1,err=dx+dy;while(true){out.add(new Point(x1,y1));if(x1==x2&&y1==y2)break;int e=2*err;if(e>=dy){err+=dy;x1+=sx;}if(e<=dx){err+=dx;y1+=sy;}}return out;}
    }
    static final class DrawCanvas extends JPanel {int[] a={-12,-8,18,13};String alg="ЦДА";int scale=18;DrawCanvas(){setPreferredSize(new Dimension(900,550));setBackground(Color.WHITE);}void setGeometry(int[] a,String alg){this.a=a;this.alg=alg;repaint();}protected void paintComponent(Graphics gg){super.paintComponent(gg);Graphics2D g=(Graphics2D)gg;g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);int scale=this.scale,cx=getWidth()/2,cy=getHeight()/2;g.setColor(new Color(226,232,240));for(int x=cx%scale;x<getWidth();x+=scale)g.drawLine(x,0,x,getHeight());for(int y=cy%scale;y<getHeight();y+=scale)g.drawLine(0,y,getWidth(),y);g.setColor(new Color(71,85,105));g.drawLine(0,cy,getWidth(),cy);g.drawLine(cx,0,cx,getHeight());for(int x=-getWidth()/scale/2;x<getWidth()/scale/2;x++)if(x%5==0)g.drawString(""+x,cx+x*scale+2,cy+14);for(int y=-getHeight()/scale/2;y<getHeight()/scale/2;y++)if(y%5==0)g.drawString(""+(-y),cx+4,cy+y*scale-2);g.setColor(BLUE);for(Point p:Raster.points(alg,a[0],a[1],a[2],a[3]))g.fillRect(cx+p.x*scale-scale/2,cy-p.y*scale-scale/2,scale-1,scale-1);g.setColor(INK);g.drawString(alg,12,20);}}

    // Лабораторная 4, вариант 1: Коэн—Сазерленд и отсечение выпуклого многоугольника.
    static final class ClippingPanel extends JPanel {
        final JTextField[] f={field("-15",4),field("-7",4),field("22",4),field("16",4),field("-8",4),field("-5",4),field("12",4),field("9",4)};
        final ClipCanvas canvas=new ClipCanvas(); final List<double[]> segments=new ArrayList<>(); boolean fileLoaded;
        ClippingPanel(){setLayout(new BorderLayout(8,8));setBorder(new EmptyBorder(16,16,16,16));setBackground(Color.WHITE);JPanel head=new JPanel(new BorderLayout());head.setOpaque(false);JLabel t=new JLabel("Отсечение, вариант 1");t.setFont(new Font("Segoe UI",Font.BOLD,22));head.add(t,BorderLayout.NORTH);head.add(label("Коэн—Сазерленд для отрезков; Сазерленд—Ходжман для выпуклого многоугольника."),BorderLayout.SOUTH);add(head,BorderLayout.NORTH);
            JPanel controls=new JPanel(new FlowLayout(FlowLayout.LEFT));controls.setOpaque(false);for(int i=0;i<8;i++){controls.add(label(new String[]{"x₁","y₁","x₂","y₂","xmin","ymin","xmax","ymax"}[i]));controls.add(f[i]);}
            JButton load=button("Загрузить набор отрезков");load.addActionListener(e->loadSegments());controls.add(load);JButton run=button("Отсечь отрезки");run.addActionListener(e->clip());controls.add(run);JButton poly=button("Отсечь выпуклый многоугольник");poly.addActionListener(e->{canvas.setPoly(true);});controls.add(poly);
            JPanel center=new JPanel(new BorderLayout());center.setOpaque(false);center.add(controls,BorderLayout.NORTH);center.add(canvas,BorderLayout.CENTER);add(center,BorderLayout.CENTER);clip();}
        void loadSegments(){JFileChooser c=new JFileChooser();if(c.showOpenDialog(this)!=JFileChooser.APPROVE_OPTION)return;try(java.util.Scanner sc=new java.util.Scanner(c.getSelectedFile(),"UTF-8")){sc.useLocale(Locale.US);int n=sc.nextInt();if(n<1||n>10000)throw new IllegalArgumentException("Число отрезков должно быть от 1 до 10000.");segments.clear();for(int i=0;i<n;i++)segments.add(new double[]{sc.nextDouble(),sc.nextDouble(),sc.nextDouble(),sc.nextDouble()});double[] w={sc.nextDouble(),sc.nextDouble(),sc.nextDouble(),sc.nextDouble()};if(w[0]>=w[2]||w[1]>=w[3])throw new IllegalArgumentException("В файле должны быть xmin < xmax и ymin < ymax.");for(int i=0;i<4;i++)f[i+4].setText(String.valueOf(w[i]));for(int i=0;i<4;i++)f[i].setText(String.valueOf(segments.get(0)[i]));fileLoaded=true;clip();}catch(Exception ex){segments.clear();fileLoaded=false;JOptionPane.showMessageDialog(this,"Не удалось прочитать файл. Формат: n, далее 4 координаты для каждого отрезка, затем xmin ymin xmax ymax.\n"+ex.getMessage());}}
        void clip(){try{double[] w=new double[4];for(int i=0;i<4;i++)w[i]=number(f[i+4],-100000,100000);if(w[0]>=w[2]||w[1]>=w[3])throw new IllegalArgumentException("Окно должно иметь xmin < xmax и ymin < ymax.");if(!fileLoaded){segments.clear();segments.add(new double[]{number(f[0],-100000,100000),number(f[1],-100000,100000),number(f[2],-100000,100000),number(f[3],-100000,100000)});}List<double[]> visible=new ArrayList<>();for(double[] q:segments)visible.add(Clip.cohen(q[0],q[1],q[2],q[3],w[0],w[1],w[2],w[3]));canvas.setLines(segments,visible,w);canvas.setPoly(false);}catch(Exception ex){JOptionPane.showMessageDialog(this,ex.getMessage());}}
    }
    static final class Clip {
        static int code(double x,double y,double a,double b,double c,double d){return (x<a?1:0)|(x>c?2:0)|(y<b?4:0)|(y>d?8:0);}
        static double[] cohen(double x1,double y1,double x2,double y2,double a,double b,double c,double d){int i1=code(x1,y1,a,b,c,d),i2=code(x2,y2,a,b,c,d);while(true){if((i1|i2)==0)return new double[]{x1,y1,x2,y2};if((i1&i2)!=0)return null;int out=i1!=0?i1:i2;double x=0,y=0;if((out&8)!=0){x=x1+(x2-x1)*(d-y1)/(y2-y1);y=d;}else if((out&4)!=0){x=x1+(x2-x1)*(b-y1)/(y2-y1);y=b;}else if((out&2)!=0){y=y1+(y2-y1)*(c-x1)/(x2-x1);x=c;}else{y=y1+(y2-y1)*(a-x1)/(x2-x1);x=a;}if(out==i1){x1=x;y1=y;i1=code(x1,y1,a,b,c,d);}else{x2=x;y2=y;i2=code(x2,y2,a,b,c,d);}}}
        static List<Point> polygon(List<Point> in,List<Point> clip){List<Point> out=in;for(int e=0;e<clip.size();e++){List<Point> input=out;out=new ArrayList<>();if(input.isEmpty())break;Point a=clip.get(e),b=clip.get((e+1)%clip.size()),s=input.get(input.size()-1);for(Point p:input){boolean pin=inside(p,a,b),sin=inside(s,a,b);if(pin){if(!sin)out.add(intersect(s,p,a,b));out.add(p);}else if(sin)out.add(intersect(s,p,a,b));s=p;}}return out;}
        static boolean inside(Point p,Point a,Point b){return (b.x-a.x)*(p.y-a.y)-(b.y-a.y)*(p.x-a.x)>=0;}
        static Point intersect(Point s,Point p,Point a,Point b){double dx=p.x-s.x,dy=p.y-s.y,ex=b.x-a.x,ey=b.y-a.y,den=dx*ey-dy*ex;if(den==0)return p;double t=((a.x-s.x)*ey-(a.y-s.y)*ex)/den;return new Point((int)Math.round(s.x+t*dx),(int)Math.round(s.y+t*dy));}
    }
    static final class ClipCanvas extends JPanel {
        List<double[]> lines=new ArrayList<>(),visible=new ArrayList<>();double[] win={-8,-5,12,9};boolean polygon;
        ClipCanvas(){setPreferredSize(new Dimension(900,520));setBackground(Color.WHITE);}
        void setLines(List<double[]> source,List<double[]> result,double[] w){lines=new ArrayList<>(source);visible=new ArrayList<>(result);win=w.clone();repaint();}
        void setPoly(boolean value){polygon=value;repaint();}
        protected void paintComponent(Graphics gg){super.paintComponent(gg);Graphics2D g=(Graphics2D)gg;int s=18,cx=getWidth()/2,cy=getHeight()/2;g.setColor(new Color(226,232,240));for(int x=cx%s;x<getWidth();x+=s)g.drawLine(x,0,x,getHeight());for(int y=cy%s;y<getHeight();y+=s)g.drawLine(0,y,getWidth(),y);g.setColor(Color.GRAY);g.drawLine(0,cy,getWidth(),cy);g.drawLine(cx,0,cx,getHeight());g.setFont(new Font("Segoe UI",Font.PLAIN,10));for(int tick=-20;tick<=20;tick+=5){int tx=cx+tick*s,ty=cy-tick*s;g.drawLine(tx,cy-3,tx,cy+3);g.drawString(String.valueOf(tick),tx+2,cy+14);g.drawLine(cx-3,ty,cx+3,ty);if(tick!=0)g.drawString(String.valueOf(tick),cx+5,ty-2);}int x=cx+(int)(win[0]*s),y=cy-(int)(win[3]*s),w=(int)((win[2]-win[0])*s),h=(int)((win[3]-win[1])*s);g.setColor(new Color(34,197,94));g.drawRect(x,y,w,h);
            if(polygon){List<Point> subject=Arrays.asList(new Point(-15,-9),new Point(16,-8),new Point(17,14),new Point(-14,15));List<Point> clip=Arrays.asList(new Point((int)win[0],(int)win[1]),new Point((int)win[2],(int)win[1]),new Point((int)win[2],(int)win[3]),new Point((int)win[0],(int)win[3]));drawPoly(g,subject,s,cx,cy,Color.LIGHT_GRAY);drawPoly(g,Clip.polygon(subject,clip),s,cx,cy,new Color(37,99,235));}
            else{g.setStroke(new BasicStroke(2));g.setColor(new Color(239,68,68));for(double[] q:lines)g.drawLine(cx+(int)(q[0]*s),cy-(int)(q[1]*s),cx+(int)(q[2]*s),cy-(int)(q[3]*s));g.setColor(BLUE);for(double[] q:visible)if(q!=null)g.drawLine(cx+(int)(q[0]*s),cy-(int)(q[1]*s),cx+(int)(q[2]*s),cy-(int)(q[3]*s));}
            g.setColor(Color.DARK_GRAY);g.drawString(polygon?"Исходный многоугольник — серый; результат отсечения — синий":"Исходные отрезки — красные; видимые части — синие",12,20);
        }
        void drawPoly(Graphics2D g,List<Point> pts,int s,int cx,int cy,Color color){if(pts.size()<3)return;Polygon p=new Polygon();for(Point q:pts)p.addPoint(cx+q.x*s,cy-q.y*s);g.setColor(color);g.drawPolygon(p);}
    }

    static void benchmarkAll(){String[] methods={"Пошаговый","ЦДА","Брезенхем: отрезок","Брезенхем: окружность"};for(String method:methods){boolean circle=method.contains("окружность");int[] a=circle?new int[]{0,0,40,0}:new int[]{-500,-211,738,493};int repeats=10000;long start=System.nanoTime();for(int i=0;i<repeats;i++)Raster.points(method,a[0],a[1],a[2],a[3]);long elapsed=System.nanoTime()-start;System.out.printf(Locale.US,"%s: 10000 запусков, %.3f ms%n",method,elapsed/1e6);}}
    public static void main(String[] args){if(args!=null&&args.length>0&&"--benchmark".equals(args[0])){benchmarkAll();return;}SwingUtilities.invokeLater(()->new GraphicsLabsApp().setVisible(true));}
}
