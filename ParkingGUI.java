package smartparking;
import java.awt.*;
import java.text.SimpleDateFormat;
import java.util.Date;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
public class ParkingGUI extends JFrame {
    private static final int[] HOURS = {2, 4, 12};
    private static final String[] PACKAGES = {"2 hours - Rs 100", "4 hours - Rs 200", "12 hours - Rs 1000"};
    private static final Color FREE_BG = new Color(220, 242, 228);
    private static final Color BUSY_BG = new Color(250, 225, 220);
    private static final SimpleDateFormat TIME = new SimpleDateFormat("hh:mm a");
    private final ParkingLot lot = new ParkingLot();
    private final JLabel lblFree = new JLabel("5", SwingConstants.CENTER);
    private final JLabel lblParked = new JLabel("0", SwingConstants.CENTER);
    private final JLabel lblWaiting = new JLabel("0", SwingConstants.CENTER);
    private final JLabel lblEntered = new JLabel("0", SwingConstants.CENTER);
    private final JLabel lblFreeSlots = new JLabel();
    private final JLabel lblMsg = new JLabel(" ");
    private final JPanel[] slotPanels = new JPanel[ParkingLot.SIZE];
    private final JLabel[] slotPlate = new JLabel[ParkingLot.SIZE];
    private final JLabel[] slotTime = new JLabel[ParkingLot.SIZE];
    private final JButton[] slotExit = new JButton[ParkingLot.SIZE];
    private final JTextField txtPlate = new JTextField(10);
    private final JComboBox<String> cmbPackage = new JComboBox<>(PACKAGES);
    private final JTextField txtFind = new JTextField(10);
    private final DefaultTableModel tableModel = new DefaultTableModel(
            new String[]{"Plate", "Slot", "Package", "In", "Out", "Fee", "Status"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final DefaultListModel<String> queueModel = new DefaultListModel<>();
    public ParkingGUI() {
        super("Smart Parking Dashboard");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));
        ((JComponent) getContentPane()).setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        add(buildTop(), BorderLayout.NORTH);
        add(buildCenter(), BorderLayout.CENTER);
        add(buildBottom(), BorderLayout.SOUTH);
        add(buildQueuePanel(), BorderLayout.EAST);
        refresh();
        new javax.swing.Timer(1000, e -> updateSlots()).start();   // live countdown
        setSize(1000, 680);
        setLocationRelativeTo(null);
    }
    // ---------- screen parts ----------
    private JPanel buildTop() {
        JPanel top = new JPanel(new BorderLayout(0, 8));
        JLabel title = new JLabel("Smart Parking");
        title.setFont(new Font("SansSerif", Font.BOLD, 26));
        top.add(title, BorderLayout.NORTH);
        JPanel stats = new JPanel(new GridLayout(1, 4, 10, 0));
        stats.add(statBox(lblFree, "free slots"));
        stats.add(statBox(lblParked, "parked"));
        stats.add(statBox(lblWaiting, "waiting"));
        stats.add(statBox(lblEntered, "cars entered"));
        top.add(stats, BorderLayout.CENTER);
        lblFreeSlots.setFont(new Font("SansSerif", Font.BOLD, 15));
        top.add(lblFreeSlots, BorderLayout.SOUTH);
        return top;
    }
    private JPanel statBox(JLabel number, String caption) {
        number.setFont(new Font("SansSerif", Font.BOLD, 30));
        JPanel p = new JPanel(new BorderLayout());
        p.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY));
        p.add(number, BorderLayout.CENTER);
        JLabel c = new JLabel(caption, SwingConstants.CENTER);
        p.add(c, BorderLayout.SOUTH);
        return p;
    }
    private JPanel buildCenter() {
        JPanel center = new JPanel(new BorderLayout(0, 10));
        JPanel slots = new JPanel(new GridLayout(1, ParkingLot.SIZE, 8, 0));
        for (int i = 0; i < ParkingLot.SIZE; i++) {
            final int index = i;
            JPanel p = new JPanel(new GridLayout(4, 1, 0, 4));
            p.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(new Color(242, 183, 5), 3),
                    BorderFactory.createEmptyBorder(6, 6, 6, 6)));
            JLabel num = new JLabel("Slot " + (i + 1), SwingConstants.CENTER);
            num.setFont(new Font("SansSerif", Font.BOLD, 16));
            slotPlate[i] = new JLabel("", SwingConstants.CENTER);
            slotPlate[i].setFont(new Font("SansSerif", Font.BOLD, 15));
            slotTime[i] = new JLabel("", SwingConstants.CENTER);
            slotExit[i] = new JButton("Car exit");
            slotExit[i].addActionListener(e -> {
                lblMsg.setText(lot.carExit(index));
                refresh();
            });
            p.add(num);
            p.add(slotPlate[i]);
            p.add(slotTime[i]);
            p.add(slotExit[i]);
            slotPanels[i] = p;
            slots.add(p);
        }
        center.add(slots, BorderLayout.NORTH);
        JTable table = new JTable(tableModel);
        table.setRowHeight(24);
        JScrollPane sp = new JScrollPane(table);
        sp.setBorder(BorderFactory.createTitledBorder("Car history"));
        center.add(sp, BorderLayout.CENTER);
        return center;
    }
    private JPanel buildQueuePanel() {
        JPanel p = new JPanel(new BorderLayout());
        p.setPreferredSize(new Dimension(180, 0));
        p.setBorder(BorderFactory.createTitledBorder("Waiting queue"));
        p.add(new JScrollPane(new JList<>(queueModel)), BorderLayout.CENTER);
        return p;
    }
    private JPanel buildBottom() {
        JPanel bottom = new JPanel(new BorderLayout(0, 6));
        JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        JButton btnPark = new JButton("Park car");
        JButton btnUndo = new JButton("Undo last action");
        JButton btnFind = new JButton("Find car");
        row.add(new JLabel("Plate:"));
        row.add(txtPlate);
        row.add(cmbPackage);
        row.add(btnPark);
        row.add(btnUndo);
        row.add(new JLabel("   Search:"));
        row.add(txtFind);
        row.add(btnFind);
        btnPark.addActionListener(e -> parkCar());
        txtPlate.addActionListener(e -> parkCar());
        btnUndo.addActionListener(e -> { lblMsg.setText(lot.undo()); refresh(); });
        btnFind.addActionListener(e -> findCar());
        txtFind.addActionListener(e -> findCar());
        bottom.add(row, BorderLayout.NORTH);
        bottom.add(lblMsg, BorderLayout.SOUTH);
        return bottom;
    }
    // ---------- actions ----------
    private void parkCar() {
        String plate = txtPlate.getText().trim().toUpperCase();
        if (plate.isEmpty()) {
            lblMsg.setText("Enter a plate number first.");
            return;
        }
        lblMsg.setText(lot.carEnter(plate, HOURS[cmbPackage.getSelectedIndex()]));
        txtPlate.setText("");
        txtPlate.requestFocus();
        refresh();
    }

    private void findCar() {
        String plate = txtFind.getText().trim().toUpperCase();
        lblMsg.setText(plate.isEmpty() ? "Enter a plate number to search." : lot.findCar(plate));
    }

    // ---------- drawing ----------
    private void updateSlots() {
        for (int i = 0; i < ParkingLot.SIZE; i++) {
            Car c = lot.getSlot(i);
            if (c == null) {
                slotPanels[i].setBackground(FREE_BG);
                slotPlate[i].setText("Free");
                slotTime[i].setText(" ");
                slotExit[i].setEnabled(false);
            } else {
                slotPanels[i].setBackground(BUSY_BG);
                slotPlate[i].setText(c.getPlate());
                slotTime[i].setText(c.timeLeftText());
                slotTime[i].setForeground(c.millisLeft() < 0 ? Color.RED : Color.DARK_GRAY);
                slotExit[i].setEnabled(true);
            }
        }
    }
    private String fmt(long t) {
        return t == 0 ? "-" : TIME.format(new Date(t));
    }
    private void refresh() {
        int free = lot.freeCount();
        lblFree.setText(String.valueOf(free));
        lblParked.setText(String.valueOf(ParkingLot.SIZE - free));
        lblWaiting.setText(String.valueOf(lot.getWaiting().size()));
        lblEntered.setText(String.valueOf(lot.enteredCount()));
        lblFreeSlots.setText(lot.freeSlotsText());
        updateSlots();
        tableModel.setRowCount(0);
        java.util.List<ParkingLot.Record> rs = lot.getRecords();
        for (int i = rs.size() - 1; i >= 0; i--) {
            ParkingLot.Record r = rs.get(i);
            tableModel.addRow(new Object[]{r.plate, r.slot == 0 ? "-" : r.slot, r.hours + " h",
                fmt(r.inAt), fmt(r.outAt), "Rs " + Car.priceFor(r.hours), r.status});
        }
        queueModel.clear();
        int n = 1;
        for (Car c : lot.getWaiting()) queueModel.addElement(n++ + ".  " + c.getPlate());
    }
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new ParkingGUI().setVisible(true));
    }
}