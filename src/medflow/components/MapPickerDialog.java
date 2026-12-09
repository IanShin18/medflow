/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package medflow.components;



import java.awt.*;
import java.util.Locale;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.BiConsumer;
import javax.swing.*;

import javafx.application.Platform;
import javafx.embed.swing.JFXPanel;
import javafx.scene.Scene;
import javafx.scene.web.WebEngine;
import javafx.scene.web.WebView;

public class MapPickerDialog {

    private static final double DEFAULT_LAT = 10.302694;
    private static final double DEFAULT_LNG = 123.887056;

    private static final Color PRIMARY = new Color(102, 81, 183);
    private static final Color BG = new Color(245, 247, 250);
    private static final Color DARK = new Color(35, 35, 45);

    public static void show(Component parent, double initialLat, double initialLng, BiConsumer<Double, Double> callback) {
        double[] result = showPicker(parent, initialLat, initialLng);

        if (result != null && callback != null) {
            callback.accept(result[0], result[1]);
        }
    }

    public static double[] showPicker(Component parent) {
        return showPicker(parent, DEFAULT_LAT, DEFAULT_LNG);
    }

    public static double[] showPicker(Component parent, double initialLat, double initialLng) {
        double startLat = isValidLatLng(initialLat, initialLng) ? initialLat : DEFAULT_LAT;
        double startLng = isValidLatLng(initialLat, initialLng) ? initialLng : DEFAULT_LNG;

        JDialog dialog = createDialog(parent);
        dialog.getContentPane().setBackground(BG);

        JPanel root = new JPanel(null);
        root.setBackground(BG);
        dialog.setContentPane(root);

        JLabel title = new JLabel("Set Location Coordinates");
        title.setFont(new Font("Segoe UI", Font.BOLD, 25));
        title.setForeground(DARK);
        title.setBounds(24, 16, 420, 34);
        root.add(title);

        JLabel subtitle = new JLabel("Click the map or drag the marker. Coordinates below update automatically.");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        subtitle.setForeground(new Color(95, 95, 110));
        subtitle.setBounds(26, 48, 720, 24);
        root.add(subtitle);

        JPanel mapShell = new JPanel(new BorderLayout());
        mapShell.setBackground(Color.WHITE);
        mapShell.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 225, 235)),
                BorderFactory.createEmptyBorder(6, 6, 6, 6)
        ));
        mapShell.setBounds(24, 85, 855, 485);
        root.add(mapShell);

        JFXPanel fxPanel = new JFXPanel();
        mapShell.add(fxPanel, BorderLayout.CENTER);

        JPanel bottomPanel = new JPanel(null);
        bottomPanel.setBackground(Color.WHITE);
        bottomPanel.setBorder(BorderFactory.createLineBorder(new Color(220, 225, 235)));
        bottomPanel.setBounds(24, 585, 855, 72);
        root.add(bottomPanel);

        JLabel lblLat = new JLabel("Latitude");
        lblLat.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblLat.setBounds(18, 8, 100, 20);
        bottomPanel.add(lblLat);

        JTextField txtLat = new JTextField(String.format(Locale.US, "%.6f", startLat));
        txtLat.setFont(new Font("Segoe UI", Font.BOLD, 13));
        txtLat.setEditable(false);
        txtLat.setFocusable(false);
        txtLat.setBackground(new Color(248, 250, 252));
        txtLat.setToolTipText("Auto-updated from the map. Use Manual Edit if needed.");
        txtLat.setBounds(18, 30, 145, 31);
        bottomPanel.add(txtLat);

        JLabel lblLng = new JLabel("Longitude");
        lblLng.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblLng.setBounds(182, 8, 100, 20);
        bottomPanel.add(lblLng);

        JTextField txtLng = new JTextField(String.format(Locale.US, "%.6f", startLng));
        txtLng.setFont(new Font("Segoe UI", Font.BOLD, 13));
        txtLng.setEditable(false);
        txtLng.setFocusable(false);
        txtLng.setBackground(new Color(248, 250, 252));
        txtLng.setToolTipText("Auto-updated from the map. Use Manual Edit if needed.");
        txtLng.setBounds(182, 30, 145, 31);
        bottomPanel.add(txtLng);

        JLabel liveStatus = new JLabel("Move the pin or choose a preset.");
        liveStatus.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        liveStatus.setForeground(new Color(100, 100, 100));
        liveStatus.setBounds(350, 8, 270, 22);
        bottomPanel.add(liveStatus);

        final double[] result = {startLat, startLng};
        final boolean[] confirmed = {false};
        final WebEngine[] engineRef = new WebEngine[1];

        JButton btnManualEdit = createButton("Manual Edit", 350, 31, 120, Color.WHITE, PRIMARY);
        btnManualEdit.setToolTipText("Use this only if you need to type exact coordinates.");
        btnManualEdit.addActionListener(e -> {
            double[] manual = showManualCoordinateDialog(dialog, result[0], result[1]);

            if (manual != null) {
                result[0] = manual[0];
                result[1] = manual[1];

                txtLat.setText(String.format(Locale.US, "%.6f", manual[0]));
                txtLng.setText(String.format(Locale.US, "%.6f", manual[1]));
                liveStatus.setText("Manual coordinates applied.");

                if (engineRef[0] != null) {
                    Platform.runLater(() -> {
                        try {
                            engineRef[0].executeScript(String.format(Locale.US,
                                    "setMarkerFromJava(%.8f, %.8f);",
                                    manual[0],
                                    manual[1]));
                        } catch (Exception ex) {
                            ex.printStackTrace();
                        }
                    });
                }
            }
        });
        bottomPanel.add(btnManualEdit);

        JButton btnConfirm = createButton("Use This Location", 685, 12, 150, new Color(22, 163, 74), Color.WHITE);
        btnConfirm.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnConfirm.addActionListener(e -> {
            try {
                /*
                 * Important:
                 * Read the live marker location directly from the map before confirming.
                 * This prevents the dialog from using an outdated textbox value.
                 */
                double[] liveCoords = readCurrentMapCoordinates(engineRef[0], result[0], result[1]);

                double lat = liveCoords[0];
                double lng = liveCoords[1];

                txtLat.setText(String.format(Locale.US, "%.6f", lat));
                txtLng.setText(String.format(Locale.US, "%.6f", lng));

                if (!isValidLatLng(lat, lng)) {
                    JOptionPane.showMessageDialog(dialog,
                            "Please select valid coordinates.\n\n"
                                    + "Latitude must be from -90 to 90.\n"
                                    + "Longitude must be from -180 to 180.\n"
                                    + "Both values cannot be 0.");
                    return;
                }

                result[0] = lat;
                result[1] = lng;
                confirmed[0] = true;
                dialog.dispose();

            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dialog,
                        "Unable to get the selected map location.\n\n"
                                + "Please click the map again or use Manual Edit.\n\n"
                                + "Details: " + ex.getMessage());
            }
        });
        bottomPanel.add(btnConfirm);

        JButton btnCancel = createButton("Cancel", 685, 43, 150, Color.WHITE, new Color(120, 120, 130));
        btnCancel.addActionListener(e -> dialog.dispose());
        bottomPanel.add(btnCancel);

        Platform.setImplicitExit(false);
        Platform.runLater(() -> {
            WebView webView = new WebView();
            WebEngine engine = webView.getEngine();
            engineRef[0] = engine;
            webView.setContextMenuEnabled(false);

            engine.locationProperty().addListener((obs, oldVal, newVal) -> {
                if (newVal != null && newVal.startsWith("mediflow://coords")) {
                    try {
                        double[] parsed = parseCoords(newVal, result[0], result[1]);
                        result[0] = parsed[0];
                        result[1] = parsed[1];

                        SwingUtilities.invokeLater(() -> {
                            txtLat.setText(String.format(Locale.US, "%.6f", parsed[0]));
                            txtLng.setText(String.format(Locale.US, "%.6f", parsed[1]));
                            liveStatus.setText(String.format(Locale.US, "Selected: %.6f, %.6f", parsed[0], parsed[1]));
                        });

                    } catch (Exception ex) {
                        ex.printStackTrace();
                    }
                }
            });

            engine.loadContent(buildMapHtml(startLat, startLng));
            fxPanel.setScene(new Scene(webView));
        });

        dialog.setVisible(true);
        return confirmed[0] ? result : null;
    }


    private static double[] readCurrentMapCoordinates(WebEngine engine, double fallbackLat, double fallbackLng) throws Exception {
        if (engine == null) {
            return new double[]{fallbackLat, fallbackLng};
        }

        CountDownLatch latch = new CountDownLatch(1);
        AtomicReference<double[]> coordsRef = new AtomicReference<>(new double[]{fallbackLat, fallbackLng});
        AtomicReference<Exception> errorRef = new AtomicReference<>();

        Platform.runLater(() -> {
            try {
                Object value = engine.executeScript(
                        "String(markerLat.toFixed(8)) + ',' + String(markerLng.toFixed(8))"
                );

                if (value != null) {
                    String[] parts = value.toString().split(",");
                    if (parts.length == 2) {
                        double lat = Double.parseDouble(parts[0]);
                        double lng = Double.parseDouble(parts[1]);
                        coordsRef.set(new double[]{lat, lng});
                    }
                }

            } catch (Exception ex) {
                errorRef.set(ex);
            } finally {
                latch.countDown();
            }
        });

        boolean completed = latch.await(2, TimeUnit.SECONDS);

        if (!completed) {
            throw new Exception("Map did not respond in time.");
        }

        if (errorRef.get() != null) {
            throw errorRef.get();
        }

        return coordsRef.get();
    }

    private static double[] showManualCoordinateDialog(Component parent, double currentLat, double currentLng) {
        JPanel panel = new JPanel(null);
        panel.setPreferredSize(new Dimension(380, 185));

        JLabel note = new JLabel("<html>Type exact coordinates only when needed. The map pin will move to the entered location.</html>");
        note.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        note.setBounds(10, 5, 350, 40);
        panel.add(note);

        JLabel lblLat = new JLabel("Latitude");
        lblLat.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblLat.setBounds(10, 55, 160, 20);
        panel.add(lblLat);

        JTextField txtLat = new JTextField(String.format(Locale.US, "%.6f", currentLat));
        txtLat.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        txtLat.setBounds(10, 78, 160, 32);
        panel.add(txtLat);

        JLabel lblLng = new JLabel("Longitude");
        lblLng.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblLng.setBounds(195, 55, 160, 20);
        panel.add(lblLng);

        JTextField txtLng = new JTextField(String.format(Locale.US, "%.6f", currentLng));
        txtLng.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        txtLng.setBounds(195, 78, 160, 32);
        panel.add(txtLng);

        JButton btnCebu = new JButton("Cebu City");
        btnCebu.setBounds(10, 128, 105, 30);
        btnCebu.addActionListener(e -> {
            txtLat.setText("10.315700");
            txtLng.setText("123.885400");
        });
        panel.add(btnCebu);

        JButton btnMandaue = new JButton("Mandaue");
        btnMandaue.setBounds(128, 128, 105, 30);
        btnMandaue.addActionListener(e -> {
            txtLat.setText("10.323600");
            txtLng.setText("123.922200");
        });
        panel.add(btnMandaue);

        JButton btnLapu = new JButton("Lapu-Lapu");
        btnLapu.setBounds(246, 128, 110, 30);
        btnLapu.addActionListener(e -> {
            txtLat.setText("10.310300");
            txtLng.setText("123.949400");
        });
        panel.add(btnLapu);

        int choice = JOptionPane.showConfirmDialog(
                parent,
                panel,
                "Manual Coordinate Entry",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE
        );

        if (choice != JOptionPane.OK_OPTION) {
            return null;
        }

        try {
            double lat = Double.parseDouble(txtLat.getText().trim());
            double lng = Double.parseDouble(txtLng.getText().trim());

            if (!isValidLatLng(lat, lng)) {
                JOptionPane.showMessageDialog(parent,
                        "Please enter valid coordinates. Latitude must be -90 to 90 and longitude must be -180 to 180.");
                return null;
            }

            return new double[]{lat, lng};

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(parent,
                    "Invalid coordinate format. Please use numeric values only.");
            return null;
        }
    }

    private static JDialog createDialog(Component parent) {
        Window owner = parent instanceof Window
                ? (Window) parent
                : SwingUtilities.getWindowAncestor(parent);

        JDialog dialog = new JDialog(owner, "Set Location Coordinates", Dialog.ModalityType.APPLICATION_MODAL);
        dialog.setSize(920, 720);
        dialog.setLocationRelativeTo(parent);
        dialog.setResizable(false);
        return dialog;
    }

    private static JButton createButton(String text, int x, int y, int w, Color bg, Color fg) {
        JButton button = new JButton(text);
        button.setBounds(x, y, w, 25);
        button.setFont(new Font("Segoe UI", Font.BOLD, 11));
        button.setBackground(bg);
        button.setForeground(fg);
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return button;
    }

    private static double[] parseCoords(String url, double fallbackLat, double fallbackLng) {
        double lat = fallbackLat;
        double lng = fallbackLng;

        int qIndex = url.indexOf('?');
        if (qIndex < 0 || qIndex + 1 >= url.length()) {
            return new double[]{lat, lng};
        }

        String query = url.substring(qIndex + 1);
        for (String part : query.split("&")) {
            if (part.startsWith("lat=")) {
                lat = Double.parseDouble(part.substring(4));
            } else if (part.startsWith("lng=")) {
                lng = Double.parseDouble(part.substring(4));
            }
        }

        return new double[]{lat, lng};
    }

    private static boolean isValidLatLng(double lat, double lng) {
        return lat >= -90 && lat <= 90
                && lng >= -180 && lng <= 180
                && !(lat == 0 && lng == 0);
    }

    private static String buildMapHtml(double lat, double lng) {
        return "<!DOCTYPE html>\n"
            + "<html>\n"
            + "<head>\n"
            + "<meta charset='utf-8'>\n"
            + "<style>\n"
            + "  * { box-sizing: border-box; margin: 0; padding: 0; }\n"
            + "  html, body { width: 100%; height: 100%; overflow: hidden; background: #eef2ff; font-family: Arial, sans-serif; }\n"
            + "  #mapContainer { position: relative; width: 100%; height: 100%; overflow: hidden; cursor: crosshair; user-select: none; -webkit-user-select: none; }\n"
            + "  #tileLayer { position: absolute; top: 0; left: 0; width: 100%; height: 100%; }\n"
            + "  #pin { position: absolute; width: 34px; height: 48px; margin-left: -17px; margin-top: -48px; cursor: grab; filter: drop-shadow(0 4px 5px rgba(0,0,0,0.45)); transition: transform 0.08s; z-index: 1000; }\n"
            + "  #pin:active { cursor: grabbing; transform: scale(1.12); }\n"
            + "  #topBadge { position: absolute; top: 14px; left: 14px; background: rgba(102,81,183,0.94); color: white; padding: 10px 14px; border-radius: 14px; font: 13px/1.4 Arial; box-shadow: 0 2px 10px rgba(0,0,0,0.24); z-index: 900; }\n"
            + "  #coordBadge { position: absolute; bottom: 12px; left: 14px; background: rgba(255,255,255,0.94); padding: 7px 12px; border-radius: 12px; font: 12px/1.5 monospace; color: #333; box-shadow: 0 2px 10px rgba(0,0,0,0.22); z-index: 900; }\n"
            + "  #zoomCtrl { position: absolute; top: 14px; right: 14px; display: flex; flex-direction: column; background: white; border-radius: 12px; box-shadow: 0 2px 10px rgba(0,0,0,0.26); overflow: hidden; z-index: 900; }\n"
            + "  .zBtn { width: 38px; height: 38px; font-size: 23px; border: none; background: white; cursor: pointer; color: #4b5563; font-weight: bold; }\n"
            + "  .zBtn:hover { background: #f3f4f6; }\n"
            + "  .zDivider { height: 1px; background: #e5e7eb; }\n"
            + "  #attribution { position: absolute; bottom: 12px; right: 12px; background: rgba(255,255,255,0.78); padding: 3px 7px; border-radius: 6px; font: 10px sans-serif; color: #555; z-index: 900; }\n"
            + "  #attribution a { color: #2563eb; text-decoration: none; }\n"
            + "</style>\n"
            + "</head>\n"
            + "<body>\n"
            + "<div id='mapContainer'>\n"
            + "  <canvas id='tileLayer'></canvas>\n"
            + "  <div id='topBadge'><b>Set Location Coordinates</b><br>Click map or drag the red pin</div>\n"
            + "  <svg id='pin' viewBox='0 0 34 48' xmlns='http://www.w3.org/2000/svg'>\n"
            + "    <path d='M17 1 C8.2 1 1 8.1 1 16.9 C1 29.1 17 47 17 47 C17 47 33 29.1 33 16.9 C33 8.1 25.8 1 17 1 Z' fill='#ef4444' stroke='#7f1d1d' stroke-width='2'/>\n"
            + "    <circle cx='17' cy='17' r='6.5' fill='white'/>\n"
            + "  </svg>\n"
            + "  <div id='zoomCtrl'><button class='zBtn' id='btnZoomIn'>+</button><div class='zDivider'></div><button class='zBtn' id='btnZoomOut'>−</button></div>\n"
            + "  <div id='coordBadge'>Lat: -- &nbsp; Lng: --</div>\n"
            + "  <div id='attribution'>© <a href='https://www.openstreetmap.org/copyright'>OpenStreetMap</a></div>\n"
            + "</div>\n"
            + "<script>\n"
            + "function latLngToPixel(lat,lng,centerLat,centerLng,zoom,cw,ch){var ts=256,scale=Math.pow(2,zoom);function project(la,ln){var x=(ln+180)/360*scale*ts;var sinLat=Math.sin(la*Math.PI/180);var y=(0.5-Math.log((1+sinLat)/(1-sinLat))/(4*Math.PI))*scale*ts;return{x:x,y:y};}var c=project(centerLat,centerLng),p=project(lat,lng);return{x:cw/2+(p.x-c.x),y:ch/2+(p.y-c.y)};}\n"
            + "function pixelToLatLng(px,py,centerLat,centerLng,zoom,cw,ch){var ts=256,scale=Math.pow(2,zoom);function project(la,ln){var x=(ln+180)/360*scale*ts;var sinLat=Math.sin(la*Math.PI/180);var y=(0.5-Math.log((1+sinLat)/(1-sinLat))/(4*Math.PI))*scale*ts;return{x:x,y:y};}var c=project(centerLat,centerLng);var wx=c.x+(px-cw/2),wy=c.y+(py-ch/2);var lng=wx/(scale*ts)*360-180;var n=Math.PI-2*Math.PI*wy/(scale*ts);var lat=180/Math.PI*Math.atan(0.5*(Math.exp(n)-Math.exp(-n)));return{lat:lat,lng:lng};}\n"
            + "var zoom=16,centerLat=" + lat + ",centerLng=" + lng + ",markerLat=" + lat + ",markerLng=" + lng + ",MIN_ZOOM=3,MAX_ZOOM=19,tileCache={};\n"
            + "var canvas=document.getElementById('tileLayer'),ctx=canvas.getContext('2d'),pin=document.getElementById('pin'),badge=document.getElementById('coordBadge');\n"
            + "function resize(){canvas.width=canvas.offsetWidth;canvas.height=canvas.offsetHeight;render();}window.addEventListener('resize',resize);\n"
            + "var servers=['a','b','c'],srvIdx=0;function loadTile(x,y,z,onload){var key=z+'/'+x+'/'+y;if(tileCache[key]){onload(tileCache[key]);return;}var sub=servers[srvIdx++%3];var img=new Image();img.crossOrigin='anonymous';img.onload=function(){tileCache[key]=img;onload(img);};img.onerror=function(){};img.src='https://'+sub+'.tile.openstreetmap.org/'+key+'.png';}\n"
            + "function render(){var cw=canvas.width,ch=canvas.height;if(!cw||!ch)return;ctx.fillStyle='#eef2ff';ctx.fillRect(0,0,cw,ch);var ts=256,scale=Math.pow(2,zoom);var sinLat=Math.sin(centerLat*Math.PI/180);var cx=(centerLng+180)/360*scale*ts;var cy=(0.5-Math.log((1+sinLat)/(1-sinLat))/(4*Math.PI))*scale*ts;var x0=cx-cw/2,y0=cy-ch/2,tx0=Math.floor(x0/ts),ty0=Math.floor(y0/ts),offX=-(x0-tx0*ts),offY=-(y0-ty0*ts);var cols=Math.ceil((cw-offX)/ts)+1,rows=Math.ceil((ch-offY)/ts)+1;for(var row=0;row<rows;row++){for(var col=0;col<cols;col++){(function(tx,ty,dx,dy){var maxTile=Math.pow(2,zoom)-1;if(tx<0||ty<0||tx>maxTile||ty>maxTile)return;loadTile(tx,ty,zoom,function(img){ctx.drawImage(img,dx,dy,ts,ts);positionPin();});})(tx0+col,ty0+row,offX+col*ts,offY+row*ts);}}positionPin();}\n"
            + "function positionPin(){var cw=canvas.width,ch=canvas.height;var px=latLngToPixel(markerLat,markerLng,centerLat,centerLng,zoom,cw,ch);pin.style.left=px.x+'px';pin.style.top=px.y+'px';badge.innerHTML='Lat: <b>'+markerLat.toFixed(6)+'</b> &nbsp; Lng: <b>'+markerLng.toFixed(6)+'</b>';}\n"
            + "function notify(){window.location.href='mediflow://coords?lat='+markerLat.toFixed(6)+'&lng='+markerLng.toFixed(6);}\n"
            + "var dragging=false,dragStartX,dragStartY,dragStartLat,dragStartLng,pinDragging=false,moved=false;\n"
            + "document.getElementById('mapContainer').addEventListener('mousedown',function(e){if(e.target===pin||pin.contains(e.target))return;dragging=true;moved=false;dragStartX=e.clientX;dragStartY=e.clientY;dragStartLat=centerLat;dragStartLng=centerLng;e.preventDefault();});\n"
            + "document.addEventListener('mousemove',function(e){if(pinDragging){var rect=canvas.getBoundingClientRect();var ll=pixelToLatLng(e.clientX-rect.left,e.clientY-rect.top,centerLat,centerLng,zoom,canvas.width,canvas.height);markerLat=ll.lat;markerLng=ll.lng;positionPin();e.preventDefault();return;}if(dragging){var cw=canvas.width,ch=canvas.height,dx=e.clientX-dragStartX,dy=e.clientY-dragStartY;if(Math.abs(dx)+Math.abs(dy)>2)moved=true;var ref=pixelToLatLng(cw/2-dx,ch/2-dy,dragStartLat,dragStartLng,zoom,cw,ch);centerLat=ref.lat;centerLng=ref.lng;render();e.preventDefault();}});\n"
            + "document.addEventListener('mouseup',function(e){if(pinDragging){notify();pinDragging=false;return;}dragging=false;});\n"
            + "document.getElementById('mapContainer').addEventListener('click',function(e){if(moved)return;if(e.target===pin||pin.contains(e.target))return;var rect=canvas.getBoundingClientRect();var ll=pixelToLatLng(e.clientX-rect.left,e.clientY-rect.top,centerLat,centerLng,zoom,canvas.width,canvas.height);markerLat=ll.lat;markerLng=ll.lng;positionPin();notify();});\n"
            + "pin.addEventListener('mousedown',function(e){pinDragging=true;e.preventDefault();e.stopPropagation();});\n"
            + "document.getElementById('mapContainer').addEventListener('wheel',function(e){zoom=Math.min(MAX_ZOOM,Math.max(MIN_ZOOM,zoom+(e.deltaY<0?1:-1)));render();e.preventDefault();},{passive:false});\n"
            + "document.getElementById('btnZoomIn').addEventListener('click',function(){zoom=Math.min(MAX_ZOOM,zoom+1);render();});document.getElementById('btnZoomOut').addEventListener('click',function(){zoom=Math.max(MIN_ZOOM,zoom-1);render();});\n"
            + "document.addEventListener('keydown',function(e){if(e.key==='+'||e.key==='='){zoom=Math.min(MAX_ZOOM,zoom+1);render();}if(e.key==='-'){zoom=Math.max(MIN_ZOOM,zoom-1);render();}});\n"
            + "function setMarkerFromJava(la,ln){markerLat=parseFloat(la);markerLng=parseFloat(ln);centerLat=markerLat;centerLng=markerLng;render();notify();}\n"
            + "window.addEventListener('load',function(){resize();});\n"
            + "</script>\n"
            + "</body></html>\n";
    }
}








