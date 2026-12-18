package view;

import app.MainApp;
import java.io.BufferedInputStream;
import java.util.Objects;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.FloatControl;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.Stop;
import javafx.scene.text.Font;
import javafx.scene.text.FontPosture;
import javafx.scene.text.FontWeight;
import model.Vehicle;

public class MenuScene {
    private static final double WIDTH = 1280, HEIGHT = 720;
    private static final String BLUE = "#54b9ff", RED = "#ff666b", WHITE = "#f2f5fa", MUTED = "#95a4b9";
    private final MainApp app;
    private final Scene scene;
    private final StackPane root = new StackPane();
    private final int[] selected = {0, 13};
    private int laps = 3;
    private final String[] categories = {"GT / FORMULA", "MOTORBIKES", "RACE TRUCKS"};
    private final int[] starts = {0, 7, 12}, ends = {7, 12, 16};
    private final String[] codes = {"GT-01", "GT-02", "PX-03", "PX-04", "F-05", "F-06", "GT-16", "GP-07", "GP-08", "SB-09", "SB-10", "SB-11", "TR-12", "TR-13", "TR-14", "TR-15"};
    private final UiAudio uiAudio = new UiAudio();

    public MenuScene(MainApp app) {
        this.app = app;
        root.setPrefSize(WIDTH, HEIGHT);
        root.setStyle("-fx-background-color: #080c12;");
        scene = new Scene(root, WIDTH, HEIGHT);
        uiAudio.playLoop();
        showHome();
    }

    private Label label(String text, double size, String color, boolean bold) {
        Label l = new Label(text);
        l.setTextFill(Color.web(color));
        l.setFont(Font.font("System", bold ? FontWeight.BOLD : FontWeight.NORMAL, size));
        return l;
    }
    private Label headline(String text, double size) {
        Label l = label(text, size, WHITE, true);
        l.setFont(Font.font("System", FontWeight.EXTRA_BOLD, FontPosture.ITALIC, size));
        return l;
    }
    private Region space() { Region r = new Region(); HBox.setHgrow(r, Priority.ALWAYS); return r; }
    private Button button(String text, String accent, boolean solid, Runnable action) {
        Button b = new Button(text);
        String normal = "-fx-background-color: " + (solid ? accent : "#151e2a") + ";-fx-text-fill: " + (solid ? "#080d15" : WHITE) + ";-fx-font-size: 13px;-fx-font-weight: bold;-fx-background-radius: 5;-fx-border-radius: 5;-fx-border-color: " + accent + ";-fx-padding: 10 16;-fx-cursor: hand;";
        String hover = "-fx-background-color: " + (solid ? accent : "#1e2a38") + ";-fx-text-fill: " + (solid ? "#080d15" : WHITE) + ";-fx-font-size: 13px;-fx-font-weight: bold;-fx-background-radius: 5;-fx-border-radius: 5;-fx-border-color: " + accent + ";-fx-border-width:1.35;-fx-padding: 10 16;-fx-effect: dropshadow(gaussian," + accent + ",10,0.22,0,0);-fx-cursor: hand;";
        b.setStyle(normal);
        b.setOnMouseEntered(e -> {
            b.setStyle(hover);
        });
        b.setOnMouseExited(e -> b.setStyle(normal));
        b.setOnAction(e -> {
            uiAudio.playClick();
            action.run();
        });
        return b;
    }
    private HBox header(String section, Node right) {
        HBox h = new HBox(18, headline("TDR", 27), label("CHAMPIONSHIP  /  " + section, 13, MUTED, true), space(), right);
        h.setAlignment(Pos.CENTER_LEFT);
        h.setPadding(new Insets(0, 38, 0, 38));
        h.setPrefHeight(65);
        h.setStyle("-fx-background-color: rgba(14,21,31,.92);-fx-border-color: transparent transparent #283648 transparent;");
        return h;
    }
    private Canvas backdrop() {
        Canvas canvas = new Canvas(WIDTH, HEIGHT);
        GraphicsContext g = canvas.getGraphicsContext2D();
        g.setFill(new LinearGradient(0,0,WIDTH,HEIGHT,false,CycleMethod.NO_CYCLE,new Stop(0,Color.web("#131f2f")),new Stop(.55,Color.web("#0b1019")),new Stop(1,Color.web("#21131b"))));
        g.fillRect(0,0,WIDTH,HEIGHT);
        g.setStroke(Color.rgb(110,150,190,.055)); g.setLineWidth(1);
        for(int i=-720;i<1280;i+=42) g.strokeLine(i,720,i+720,0);
        g.setFill(new LinearGradient(0,0,0,HEIGHT,false,CycleMethod.NO_CYCLE,new Stop(0,Color.rgb(2,6,10,.0)),new Stop(.6,Color.rgb(3,6,10,.16)),new Stop(1,Color.rgb(3,6,10,.42))));
        g.fillRect(0,0,WIDTH,HEIGHT);
        return canvas;
    }
    private Image menuShowcase() {
        return new Image(Objects.requireNonNull(MenuScene.class.getResourceAsStream("assets/menu_showcase.png")));
    }
    private void showHome() {
        VBox page = new VBox();
        page.getChildren().add(header("MAIN MENU", label("LOCAL MULTIPLAYER   /   01 CIRCUIT", 12, MUTED, true)));
        HBox content = new HBox(32); content.setPadding(new Insets(31,38,20,38));
        VBox copy = new VBox(16); copy.setPrefWidth(445); copy.setMinWidth(445); copy.setAlignment(Pos.CENTER_LEFT);
        Label kicker = label(
        "02 DRIVERS   /   " + VehicleSkin.OPTIONS.length
        + " LIVERIES   /   01 ARENA",
        12, BLUE, true
        ); 
        Label title = headline("TOP-DOWN\nRACING", 70); title.setLineSpacing(-10);
        Label edition = label("C H A M P I O N S H I P   E D I T I O N", 14, "#e3aa68", true);
        Label desc = label("Choose your machine. Own the circuit.\nTwo drivers. One finish line.", 17, MUTED, false);
        Button garage = button("ENTER GARAGE   >", BLUE, true, this::showGarage); garage.setPrefSize(390,56); garage.setMaxWidth(390);
        Button quick = button("QUICK RACE   >", "#70829a", false, this::handleStartRace); quick.setPrefSize(390,48); quick.setMaxWidth(390);
        copy.getChildren().addAll(kicker,title,edition,desc,garage,quick);

        VBox hero = new VBox(0); hero.setPrefWidth(727); hero.setMaxWidth(727); hero.setStyle("-fx-background-color:#101925;-fx-border-color:#35455a;-fx-border-width:1;");
        Image circuit = menuShowcase();
        ImageView photo = new ImageView(circuit); photo.setFitWidth(725); photo.setFitHeight(435); photo.setPreserveRatio(false);
        StackPane heroImage = new StackPane(photo);
        heroImage.setPrefSize(725,435);
        VBox badge = new VBox(5, label("FEATURED ARENA", 11, MUTED, true), label("Neon Night Circuit", 24, WHITE, true), label("Realistic stadium lighting, cheering crowd, race-ready track design.", 12, "#dce6f2", false));
        badge.setPadding(new Insets(12,15,12,15));
        badge.setMaxWidth(330);
        badge.setStyle("-fx-background-color: rgba(6,10,17,.75); -fx-background-radius: 8; -fx-border-color: rgba(255,255,255,.12); -fx-border-radius: 8;");
        StackPane.setAlignment(badge, Pos.BOTTOM_LEFT);
        StackPane.setMargin(badge, new Insets(0,0,16,16));
        heroImage.getChildren().add(badge);
        HBox photoLabel = new HBox(10,label("01   NIGHT CIRCUIT",18,WHITE,true),space(),label("LIVE CHAMPIONSHIP VISUAL",11,MUTED,true)); photoLabel.setAlignment(Pos.CENTER_LEFT); photoLabel.setPadding(new Insets(15,18,15,18));
        hero.getChildren().addAll(heroImage,photoLabel); content.getChildren().addAll(copy,hero);
        HBox bottom = new HBox(28,label("P1   W / A / S / D",14,BLUE,true),label("P2   ARROW KEYS",14,RED,true),space(),label("GT  •  FORMULA  •  MOTOGP  •  RACE TRUCK",12,MUTED,true));
        bottom.setAlignment(Pos.CENTER_LEFT); bottom.setPadding(new Insets(15,38,15,38)); bottom.setStyle("-fx-background-color:#101722;-fx-border-color:#273647 transparent transparent transparent;");
        page.getChildren().addAll(content,bottom); root.getChildren().setAll(backdrop(),page);
    }

    private void showGarage() {
        VBox page = new VBox(0);
        page.getChildren().add(header("VEHICLE GARAGE",button("<  MAIN MENU", "#73839a",false,this::showHome)));
        HBox heading = new HBox(16,headline("BUILD YOUR GRID",31),space(),label("SELECT A CLASS AND LIVERY FOR EACH DRIVER",12,MUTED,true));
        heading.setAlignment(Pos.CENTER_LEFT); heading.setPadding(new Insets(12,38,10,38));
        HBox bays = new HBox(18, new GarageBay(0).panel, new GarageBay(1).panel); bays.setAlignment(Pos.CENTER); bays.setPadding(new Insets(0,38,0,38));
        HBox lapButtons = new HBox(6); lapButtons.setAlignment(Pos.CENTER_LEFT);
        refreshLapButtons(lapButtons);
        Button start = button("START RACE   >", "#e7b76b",true,this::handleStartRace); start.setPrefSize(228,49);
        HBox footer = new HBox(16,label("RACE LAPS",14,WHITE,true),lapButtons,space(),label("SAME PHYSICS  /  CUSTOM LIVERIES",11,MUTED,true),start); footer.setAlignment(Pos.CENTER_LEFT); footer.setPadding(new Insets(13,38,10,38));
        page.getChildren().addAll(heading,bays,footer); root.getChildren().setAll(backdrop(),page);
    }
    private void refreshLapButtons(HBox row) {
        row.getChildren().clear();
        for(int i=1;i<=5;i++){final int count=i; Button b=button(Integer.toString(i),laps==i?BLUE:"#47566a",laps==i,()->{laps=count;refreshLapButtons(row);}); b.setPrefWidth(39); row.getChildren().add(b);}    }
    private int category(int index) {return index<7?0:index<12?1:2;}
    private Image skin(int index) {Vehicle v=VehicleSkin.create(VehicleSkin.OPTIONS[index]); return RacingArt.image(VehicleSkin.file(v,"car_blue"));}

    private class GarageBay {
        final int player;
        final String accent;
        final VBox panel = new VBox(8);
        final HBox tabs = new HBox(6);
        final GridPane tiles = new GridPane();
        final Canvas preview = new Canvas(550,174);
        final Label name = label("",20,WHITE,true), detail = label("",11,MUTED,true);
        final HBox stats = new HBox(9);
        int activeCategory;
        GarageBay(int player) {
            this.player=player; accent=player==0?BLUE:RED; activeCategory=category(selected[player]);
            panel.setPrefWidth(593); panel.setMinWidth(593); panel.setMaxWidth(593); panel.setPadding(new Insets(12,19,12,19));
            panel.setStyle("-fx-background-color:#111923;-fx-border-color:#34475a;-fx-border-width:1;-fx-background-radius:8;-fx-border-radius:8;");
            HBox top = new HBox(10,label(player==0?"01  /  PLAYER ONE":"02  /  PLAYER TWO",15,accent,true),space(),label(player==0?"W A S D":"ARROW KEYS",11,MUTED,true)); top.setAlignment(Pos.CENTER_LEFT);
            HBox selection = new HBox(10,name,space(),detail); selection.setAlignment(Pos.CENTER_LEFT);
            tiles.setHgap(6); tiles.setVgap(6); tiles.setPrefHeight(128); tiles.setMinHeight(128); tiles.setMaxHeight(128);
            panel.getChildren().addAll(top,preview,selection,stats,tabs,tiles); refresh();
        }
        void refresh(){
            int index = selected[player]; String[] parts=VehicleSkin.OPTIONS[index].split(" / ");
            name.setText(parts[0].toUpperCase()+"  /  "+parts[1]); detail.setText(codes[index]+"  •  SELECTED");
            Vehicle v=VehicleSkin.create(VehicleSkin.OPTIONS[index]);
            stats.getChildren().setAll(stat("TOP SPEED",v.getMaxSpeed(),380),stat("ACCELERATION",v.getAcceleration(),320),stat("HANDLING",v.getHandling(),240));
            drawPreview(index); tabs.getChildren().clear();
            for(int i=0;i<3;i++){final int cat=i;Button b=button(categories[i],activeCategory==i?accent:"#3a485a",activeCategory==i,()->{activeCategory=cat;selected[player]=starts[cat];refresh();});b.setPrefWidth(179);tabs.getChildren().add(b);}            tiles.getChildren().clear();
            int columns=activeCategory==0?4:3;
            double tileWidth=activeCategory==0?134:179;
            for(int i=starts[activeCategory];i<ends[activeCategory];i++){
                final int choice=i; int offset=i-starts[activeCategory];
                ImageView thumb=new ImageView(skin(i)); thumb.setFitWidth(activeCategory==0?50:72);thumb.setFitHeight(48);thumb.setPreserveRatio(true);
                String[] p=VehicleSkin.OPTIONS[i].split(" / ");
                VBox text=new VBox(3,label(p[0],11,WHITE,true),label(p[1],10,i==index?accent:MUTED,false)); text.setAlignment(Pos.CENTER_LEFT);
                HBox graphic=new HBox(4,thumb,text);graphic.setAlignment(Pos.CENTER_LEFT);
                Button tile=new Button();tile.setGraphic(graphic);tile.setPrefSize(tileWidth,60);tile.setMinSize(tileWidth,60);tile.setMaxSize(tileWidth,60);
                tile.setStyle("-fx-padding:3 5;-fx-cursor:hand;-fx-background-color:"+(i==index?"#253449":"#19232f")+";-fx-background-radius:5;-fx-border-radius:5;-fx-border-color:"+(i==index?accent:"#344357")+";");
                tile.setOnAction(e->{uiAudio.playClick(); selected[player]=choice;refresh();});tiles.add(tile,offset%columns,offset/columns);
            }
        }
        VBox stat(String title,double value,double max){
            HBox labels=new HBox(4,label(title,10,MUTED,true),space(),label(String.format("%.0f",value),11,WHITE,true));
            Region fill=new Region();fill.setPrefSize(168*Math.min(1,value/max),4);fill.setMaxWidth(168*Math.min(1,value/max));fill.setStyle("-fx-background-color:"+accent+";-fx-background-radius:2;");
            StackPane bar=new StackPane(fill);bar.setAlignment(Pos.CENTER_LEFT);bar.setPrefSize(168,4);bar.setMaxSize(168,4);bar.setStyle("-fx-background-color:#2c3949;-fx-background-radius:2;");
            VBox box=new VBox(5,labels,bar);box.setPrefWidth(177);return box;
        }
        void drawPreview(int index){
            GraphicsContext g=preview.getGraphicsContext2D();double w=preview.getWidth(),h=preview.getHeight();
            g.setFill(new LinearGradient(0,0,w,h,false,CycleMethod.NO_CYCLE,new Stop(0,Color.web("#253346")),new Stop(.55,Color.web("#101822")),new Stop(1,Color.web("#080d15"))));g.fillRect(0,0,w,h);
            g.setStroke(Color.rgb(148,170,195,.13));g.setLineWidth(1);for(int x=-150;x<w;x+=42)g.strokeLine(x,h,x+155,0);
            g.setFill(Color.rgb(4,8,13,.8));g.fillOval(91,28,365,124);g.setStroke(Color.web(accent,.65));g.setLineWidth(2);g.strokeOval(91,28,365,124);
            g.setStroke(Color.rgb(230,240,255,.14));g.strokeOval(109,38,329,104);
            Image img=skin(index);double iw=285,ih=iw*img.getHeight()/img.getWidth();g.drawImage(img,(w-iw)/2,(h-ih)/2,iw,ih);
            g.setFill(Color.web(accent));g.setFont(Font.font("System",FontWeight.BOLD,13));g.fillText("BAY 0"+(player+1),14,22);
            g.setFill(Color.web(MUTED));g.setFont(Font.font("System",11));g.fillText("LIVERY / "+codes[index],14,h-12);g.fillText("TOP VIEW",w-78,h-12);
        }
    }
    private void handleStartRace(){
        Vehicle v1=VehicleSkin.create(VehicleSkin.OPTIONS[selected[0]]),v2=VehicleSkin.create(VehicleSkin.OPTIONS[selected[1]]);
        if(app!=null&&v1!=null&&v2!=null) {
            uiAudio.stopLoop();
            app.startRace(v1,v2,laps);
        }
    }
    public Scene getScene(){return scene;}

    private static final class UiAudio {
        private Clip loopClip;
        void playLoop() {
            stopLoop();
            loopClip = createClip("assets/menu_loop.wav", -7f);
            if (loopClip != null) {
                loopClip.loop(Clip.LOOP_CONTINUOUSLY);
                loopClip.start();
            }
        }
        void stopLoop() {
            if (loopClip != null) {
                loopClip.stop();
                loopClip.close();
                loopClip = null;
            }
        }
        void playClick() { fire("assets/ui_click.wav", -12f); }
        private void fire(String asset, float gainDb) {
            Clip clip = createClip(asset, gainDb);
            if (clip == null) {
                return;
            }
            clip.addLineListener(event -> {
                if (event.getType() == javax.sound.sampled.LineEvent.Type.STOP
                        || event.getType() == javax.sound.sampled.LineEvent.Type.CLOSE) {
                    clip.close();
                }
            });
            clip.start();
        }
        private Clip createClip(String asset, float gainDb) {
            try (AudioInputStream in = AudioSystem.getAudioInputStream(new BufferedInputStream(Objects.requireNonNull(MenuScene.class.getResourceAsStream(asset))))) {
                Clip clip = AudioSystem.getClip();
                clip.open(in);
                if (clip.isControlSupported(FloatControl.Type.MASTER_GAIN)) {
                    FloatControl gain = (FloatControl) clip.getControl(FloatControl.Type.MASTER_GAIN);
                    gain.setValue(Math.max(gain.getMinimum(), Math.min(gain.getMaximum(), gainDb)));
                }
                return clip;
            } catch (Exception ex) {
                return null;
            }
        }
    }
}
