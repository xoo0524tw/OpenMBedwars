package de.marcely.bedwars.window;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Desktop;
import java.awt.Dimension;
import java.awt.EventQueue;
import java.awt.Font;
import java.awt.Toolkit;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.BufferedInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.URL;
import java.net.URLConnection;
import java.util.Timer;
import java.util.TimerTask;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.swing.ImageIcon;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

public final class Window extends JFrame {
   private static final long serialVersionUID = 1L;
   private final WindowProgressButton wndwbtnSongWhereIs;
   private final JPanel contentPane;
   private final JTable table;

   public static void main(String[] var0) {
      EventQueue.invokeLater(new Runnable() {
         @Override
         public void run() {
            try {
               Window var1 = new Window();
               var1.setVisible(true);
            } catch (Exception var2) {
               var2.printStackTrace();
            }
         }
      });
   }

   public Window() {
      Dimension var1 = Toolkit.getDefaultToolkit().getScreenSize();
      this.setUndecorated(true);
      this.setOpacity(0.9F);
      this.setBackground(Color.BLACK);
      this.setAutoRequestFocus(false);
      this.setAlwaysOnTop(true);
      this.setResizable(false);
      this.setType(java.awt.Window.Type.POPUP);
      this.setIconImage(Toolkit.getDefaultToolkit().getImage(Window.class.getResource("/assets/icon.png")));
      this.setTitle("Marcely's Bedwars");
      this.setDefaultCloseOperation(3);
      this.setBounds(0, 0, 647, 330);
      this.setLocation(var1.width / 2 - this.getSize().width / 2, var1.height / 2 - this.getSize().height);
      this.contentPane = new WindowPanel();
      this.contentPane.setBackground(Color.GRAY);
      this.contentPane.setBorder(new EmptyBorder(5, 5, 5, 5));
      this.setContentPane(this.contentPane);
      this.contentPane.setLayout(null);
      JPanel var2 = new JPanel();
      var2.setBackground(new Color(0.0F, 0.0F, 0.0F, 0.2F));
      var2.setBounds(0, 0, 647, 29);
      MouseAdapter var3 = new MouseAdapter() {
         private int dragOffsetX;
         private int dragOffsetY;

         @Override
         public void mousePressed(MouseEvent var1) {
            this.dragOffsetX = var1.getX();
            this.dragOffsetY = var1.getY();
         }

         @Override
         public void mouseDragged(MouseEvent var1) {
            Window.this.setLocation(var1.getXOnScreen() - this.dragOffsetX, var1.getYOnScreen() - this.dragOffsetY);
         }
      };
      var2.addMouseMotionListener(var3);
      var2.addMouseListener(var3);
      this.contentPane.add(var2);
      WindowButton var4 = new WindowButton("X");
      var4.setBackground(new Color(1.0F, 0.0F, 0.0F, 0.3F));
      var4.setRolloverColor(new Color(1.0F, 0.2F, 0.2F, 0.15F));
      var4.setPressColor(new Color(1.0F, 0.0F, 0.0F, 0.4F));
      var4.setForeground(new Color(0.8F, 0.5F, 0.4F));
      var4.addActionListener(new ActionListener() {
         @Override
         public void actionPerformed(ActionEvent var1) {
            System.exit(0);
         }
      });
      var2.setLayout(new BorderLayout(0, 0));
      var2.add(var4, "East");
      JLabel var5 = new JLabel("");
      var5.setForeground(Color.WHITE);
      var5.setBounds(59, 40, 517, 74);
      this.contentPane.add(var5);
      var5.setHorizontalAlignment(0);
      var5.setIcon(new ImageIcon(Window.class.getResource("/assets/logo.png")));
      DefaultTableModel var6 = new DefaultTableModel(new Object[]{"Key", "Value"}, 0);
      var6.addRow(new Object[]{"Author", "Marcel Seibel"});
      var6.addRow(new Object[]{"Gratitude", "Christian Azzam"});
      var6.addRow(new Object[]{"Version", "5.5.9.1"});
      var6.addRow(new Object[]{"E-Mail", "support@marcely.de"});
      this.table = new JTable(var6);
      this.table.setForeground(Color.WHITE);
      this.table.setFont(new Font("Dialog", 1, 11));
      this.table.setBounds(244, 262, 190, 120);
      this.table.setEnabled(false);
      this.table.setBackground(new Color(0, 0, 0, 0));
      this.table.setShowGrid(false);
      this.table.getColumnModel().getColumn(0).setPreferredWidth(0);
      this.contentPane.add(this.table);
      WindowButton var7 = new WindowButton("Visit MBedwars.com");
      var7.addActionListener(new ActionListener() {
         @Override
         public void actionPerformed(ActionEvent var1) {
            Window.openPage("https://mbedwars.com");
         }
      });
      var7.setBackground(new Color(0.0F, 0.0F, 0.0F, 0.2F));
      var7.setPressColor(new Color(0.0F, 0.0F, 0.0F, 0.4F));
      var7.setRolloverColor(new Color(0.0F, 0.0F, 0.0F, 0.25F));
      var7.setForeground(Color.WHITE);
      var7.setBounds(452, 293, 195, 37);
      this.contentPane.add(var7);
      WindowButton var8 = new WindowButton("Open Wiki");
      var8.addActionListener(new ActionListener() {
         @Override
         public void actionPerformed(ActionEvent var1) {
            Window.openPage("https://s.marcely.de/bwwiki");
         }
      });
      var8.setRolloverColor(new Color(0.0F, 0.0F, 0.0F, 0.25F));
      var8.setPressColor(new Color(0.0F, 0.0F, 0.0F, 0.4F));
      var8.setForeground(Color.WHITE);
      var8.setBackground(new Color(0.0F, 0.0F, 0.0F, 0.2F));
      var8.setBounds(452, 256, 195, 37);
      this.contentPane.add(var8);
      this.wndwbtnSongWhereIs = new WindowProgressButton("\"Where Is My Mind\" Remix");
      this.wndwbtnSongWhereIs.addActionListener(new ActionListener() {
         @Override
         public void actionPerformed(ActionEvent var1) {
            Window.openPage("https://s.marcely.de/mbwsong");
         }
      });
      this.wndwbtnSongWhereIs.setPressColor(new Color(0.0F, 0.0F, 0.0F, 0.5F));
      this.wndwbtnSongWhereIs.setForeground(Color.WHITE);
      this.wndwbtnSongWhereIs.setBackground(new Color(0.0F, 0.0F, 0.0F, 0.2F));
      this.wndwbtnSongWhereIs.setProgressColor(new Color(0.25F, 0.25F, 0.25F, 0.2F));
      this.wndwbtnSongWhereIs.setProgressPressColor(new Color(0.25F, 0.4F, 0.25F, 0.5F));
      this.wndwbtnSongWhereIs.setBounds(0, 307, 219, 23);
      this.contentPane.add(this.wndwbtnSongWhereIs);
      (new Thread() {
         @Override
         public void run() {
            try {
               URLConnection var1x = new URL("https://public.marcely.de/data/img/products/mbedwars/song2.wav").openConnection();
               var1x.addRequestProperty("User-Agent", "Mozilla/4.0 (compatible; MSIE 6.0; Windows NT 5.1)");
               InputStream var2x = var1x.getInputStream();
               BufferedInputStream var3x = new BufferedInputStream(var2x);
               AudioInputStream var4x = AudioSystem.getAudioInputStream(var3x);
               final Clip var5x = AudioSystem.getClip();
               var5x.open(var4x);
               var5x.start();
               var5x.loop(-1);
               new Timer().schedule(new TimerTask() {
                  @Override
                  public void run() {
                     Window.this.wndwbtnSongWhereIs.setProgress((float)((double)var5x.getFramePosition() / var5x.getFrameLength()) * 100.0F % 100.0F);
                  }
               }, 100L, 100L);
            } catch (Exception var6x) {
               var6x.printStackTrace();
               Window.this.wndwbtnSongWhereIs.setProgressColor(new Color(1.0F, 0.0F, 0.0F, 0.5F));
               Window.this.wndwbtnSongWhereIs.setBackground(new Color(1.0F, 0.0F, 0.0F, 0.5F));
            }
         }
      }).start();
   }

   private static void openPage(String var0) {
      try {
         Desktop.getDesktop().browse(new URI(var0));
      } catch (IOException | URISyntaxException var2) {
         var2.printStackTrace();
      }
   }
}
