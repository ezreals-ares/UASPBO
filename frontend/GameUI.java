/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package frontend;

/**
 *
 * @author Nawaf Azril A
 */
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import java.awt.*;
import java.io.OutputStream;
import java.io.PrintStream;
import java.util.ArrayList;
import java.util.List;

public class GameUI extends JFrame {

    // --- COLORS & FONTS ---
    private final Color PRIMARY_COLOR = new Color(52, 152, 219); // Biru Modern
    private final Color DANGER_COLOR = new Color(231, 76, 60);   // Merah Modern
    private final Color SUCCESS_COLOR = new Color(46, 204, 113); // Hijau Modern
    private final Color BG_COLOR = new Color(236, 240, 241);     // Abu-abu Terang
    private final Color DARK_BG = new Color(44, 62, 80);         // Biru Gelap (untuk Log)
    
    private final Font MAIN_FONT = new Font("Segoe UI", Font.PLAIN, 14);
    private final Font HEADER_FONT = new Font("Segoe UI", Font.BOLD, 16);
    private final Font LOG_FONT = new Font("Consolas", Font.PLAIN, 13);

    // Komponen UI Hero
    private JTextField txtHeroName, txtHeroHP, txtHeroAP, txtHeroLevel;
    
    // Komponen UI Enemy
    private JTextField txtEnemyName, txtEnemyHP, txtEnemyAP, txtEnemyThreat;
    private JComboBox<String> comboEnemyType;
    private JList<String> listEnemiesUI;
    private DefaultListModel<String> listModelEnemies;
    
    // Komponen UI Skill (UPDATED)
    private JTextField txtSkillName, txtSkillValue;
    private JComboBox<String> comboSkillType;
    private JList<String> listSkillsUI;
    private DefaultListModel<String> listModelSkills;
    
    // Komponen UI Log
    private JTextArea logArea;
    
    // Data Game
    private Player player;
    private List<Character> enemies;

    public GameUI() {
        super("Turn-Based Battle Simulator - Full Manager");
        this.enemies = new ArrayList<>();
        
        // Setup Window
        setSize(1000, 700); // Sedikit diperbesar
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        getContentPane().setBackground(BG_COLOR);
        
        // Custom Tabbed Pane
        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.setFont(MAIN_FONT);
        
        // === TAB 1: HERO SETUP ===
        tabbedPane.addTab("  1. Hero Setup  ", createHeroPanel());

        // === TAB 2: ENEMY MANAGEMENT ===
        tabbedPane.addTab("  2. Enemy Squad  ", createEnemyPanel());

        // === TAB 3: SKILL MANAGER (UPDATED) ===
        tabbedPane.addTab("  3. Skill Manager  ", createSkillPanel());

        // === TAB 4: BATTLE ARENA ===
        tabbedPane.addTab("  4. Battle Simulation  ", createBattlePanel());

        // Container Padding
        JPanel container = new JPanel(new BorderLayout());
        container.setBackground(BG_COLOR);
        container.setBorder(new EmptyBorder(10, 10, 10, 10));
        container.add(tabbedPane, BorderLayout.CENTER);

        add(container);
        
        // Init Default
        setHero(false); 
    }

    // ========================================================================
    //                          PANEL CREATION
    // ========================================================================

    private JPanel createHeroPanel() {
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(Color.WHITE);
        mainPanel.setBorder(new EmptyBorder(30, 50, 30, 50));

        // Header
        JLabel lblHeader = new JLabel("Konfigurasi Hero Utama", JLabel.CENTER);
        lblHeader.setFont(new Font("Segoe UI", Font.BOLD, 24));
        lblHeader.setForeground(PRIMARY_COLOR);
        lblHeader.setBorder(new EmptyBorder(0, 0, 30, 0));
        mainPanel.add(lblHeader, BorderLayout.NORTH);

        // Form Grid
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(Color.WHITE);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        txtHeroName = addLabeledInput(formPanel, "Nama Hero:", 0, "Yuusha", gbc);
        txtHeroHP = addLabeledInput(formPanel, "Base HP:", 1, "250", gbc);
        txtHeroAP = addLabeledInput(formPanel, "Attack Power:", 2, "45", gbc);
        txtHeroLevel = addLabeledInput(formPanel, "Start Level:", 3, "10", gbc);

        // Button
        JButton btnSetHero = new JButton("SIMPAN DATA HERO");
        styleButton(btnSetHero, PRIMARY_COLOR);
        btnSetHero.addActionListener(e -> setHero(true));
        
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        btnPanel.setBackground(Color.WHITE);
        btnPanel.setBorder(new EmptyBorder(20, 0, 0, 0));
        btnPanel.add(btnSetHero);
        
        mainPanel.add(formPanel, BorderLayout.CENTER);
        mainPanel.add(btnPanel, BorderLayout.SOUTH);
        
        return mainPanel;
    }

    private JPanel createEnemyPanel() {
        JPanel mainPanel = new JPanel(new BorderLayout(15, 15));
        mainPanel.setBackground(BG_COLOR);
        mainPanel.setBorder(new EmptyBorder(15, 15, 15, 15));

        // LIST
        listModelEnemies = new DefaultListModel<>();
        listEnemiesUI = new JList<>(listModelEnemies);
        listEnemiesUI.setFont(MAIN_FONT);
        listEnemiesUI.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        listEnemiesUI.setFixedCellHeight(30);
        listEnemiesUI.addListSelectionListener(e -> loadSelectedEnemy());
        
        JScrollPane scrollList = new JScrollPane(listEnemiesUI);
        scrollList.setPreferredSize(new Dimension(280, 0));
        scrollList.setBorder(BorderFactory.createTitledBorder(null, "Daftar Pasukan Musuh", TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, HEADER_FONT));
        mainPanel.add(scrollList, BorderLayout.WEST);

        // FORM
        JPanel centerPanel = new JPanel(new BorderLayout());
        centerPanel.setOpaque(false);
        
        JPanel formWrapper = new JPanel(new GridBagLayout());
        formWrapper.setBackground(Color.WHITE);
        formWrapper.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Color.LIGHT_GRAY, 1),
                new EmptyBorder(20, 20, 20, 20)
        ));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 5, 8, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        addLabel(formWrapper, "Tipe Musuh:", 0, gbc);
        comboEnemyType = new JComboBox<>(new String[]{"Monster Biasa", "Boss Monster"});
        comboEnemyType.setFont(MAIN_FONT);
        gbc.gridx = 1; gbc.gridy = 0;
        formWrapper.add(comboEnemyType, gbc);

        txtEnemyName = addLabeledInput(formWrapper, "Nama:", 1, "Goblin", gbc);
        txtEnemyHP = addLabeledInput(formWrapper, "Max HP:", 2, "100", gbc);
        txtEnemyAP = addLabeledInput(formWrapper, "Attack Power:", 3, "20", gbc);
        txtEnemyThreat = addLabeledInput(formWrapper, "Threat (1-5):", 4, "2", gbc);
        
        centerPanel.add(formWrapper, BorderLayout.CENTER);

        // BUTTONS
        JPanel buttonPanel = new JPanel(new GridLayout(1, 4, 10, 0));
        buttonPanel.setOpaque(false);
        buttonPanel.setBorder(new EmptyBorder(10, 0, 0, 0));
        
        JButton btnAdd = new JButton("Tambah");
        styleButton(btnAdd, SUCCESS_COLOR);
        btnAdd.addActionListener(e -> addEnemy());
        
        JButton btnUpdate = new JButton("Update");
        styleButton(btnUpdate, new Color(243, 156, 18)); // Orange
        btnUpdate.addActionListener(e -> updateEnemy());
        
        JButton btnDelete = new JButton("Hapus");
        styleButton(btnDelete, DANGER_COLOR);
        btnDelete.addActionListener(e -> deleteEnemy());

        JButton btnClear = new JButton("Reset");
        styleButton(btnClear, Color.GRAY);
        btnClear.addActionListener(e -> clearEnemyForm());

        buttonPanel.add(btnAdd);
        buttonPanel.add(btnUpdate);
        buttonPanel.add(btnDelete);
        buttonPanel.add(btnClear);

        centerPanel.add(buttonPanel, BorderLayout.SOUTH);
        mainPanel.add(centerPanel, BorderLayout.CENTER);
        
        return mainPanel;
    }

    private JPanel createSkillPanel() {
        JPanel mainPanel = new JPanel(new BorderLayout(15, 15));
        mainPanel.setBackground(BG_COLOR);
        mainPanel.setBorder(new EmptyBorder(15, 15, 15, 15));

        // -- KIRI: LIST SKILL --
        listModelSkills = new DefaultListModel<>();
        listSkillsUI = new JList<>(listModelSkills);
        listSkillsUI.setFont(MAIN_FONT);
        listSkillsUI.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        listSkillsUI.setFixedCellHeight(30);
        listSkillsUI.addListSelectionListener(e -> loadSelectedSkill());
        
        JScrollPane scrollList = new JScrollPane(listSkillsUI);
        scrollList.setPreferredSize(new Dimension(280, 0));
        scrollList.setBorder(BorderFactory.createTitledBorder(null, "Daftar Skill Hero", TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, HEADER_FONT));
        mainPanel.add(scrollList, BorderLayout.WEST);

        // -- TENGAH: FORM SKILL --
        JPanel centerPanel = new JPanel(new BorderLayout());
        centerPanel.setOpaque(false);
        
        JPanel formWrapper = new JPanel(new GridBagLayout());
        formWrapper.setBackground(Color.WHITE);
        formWrapper.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Color.LIGHT_GRAY, 1),
                new EmptyBorder(20, 20, 20, 20)
        ));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 5, 10, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        // Combo Box
        addLabel(formWrapper, "Pilih Tipe Skill:", 0, gbc);
        comboSkillType = new JComboBox<>(new String[]{"Heal Skill", "Piercing Strike"});
        comboSkillType.setFont(MAIN_FONT);
        gbc.gridx = 1; gbc.gridy = 0;
        formWrapper.add(comboSkillType, gbc);

        txtSkillName = addLabeledInput(formWrapper, "Nama (Visual Saja):", 1, "My Skill", gbc);
        txtSkillValue = addLabeledInput(formWrapper, "Value (Heal/Mult):", 2, "1.5", gbc);

        centerPanel.add(formWrapper, BorderLayout.CENTER);

        // -- BAWAH: TOMBOL AKSI --
        JPanel buttonPanel = new JPanel(new GridLayout(1, 4, 10, 0));
        buttonPanel.setOpaque(false);
        buttonPanel.setBorder(new EmptyBorder(10, 0, 0, 0));
        
        JButton btnAdd = new JButton("Tambah");
        styleButton(btnAdd, SUCCESS_COLOR);
        btnAdd.addActionListener(e -> addSkill());
        
        JButton btnUpdate = new JButton("Update");
        styleButton(btnUpdate, new Color(243, 156, 18)); // Orange
        btnUpdate.addActionListener(e -> updateSkill());
        
        JButton btnDelete = new JButton("Hapus");
        styleButton(btnDelete, DANGER_COLOR);
        btnDelete.addActionListener(e -> deleteSkill());

        JButton btnClear = new JButton("Reset");
        styleButton(btnClear, Color.GRAY);
        btnClear.addActionListener(e -> clearSkillForm());

        buttonPanel.add(btnAdd);
        buttonPanel.add(btnUpdate);
        buttonPanel.add(btnDelete);
        buttonPanel.add(btnClear);

        centerPanel.add(buttonPanel, BorderLayout.SOUTH);
        mainPanel.add(centerPanel, BorderLayout.CENTER);

        return mainPanel;
    }

    private JPanel createBattlePanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(BG_COLOR);
        panel.setBorder(new EmptyBorder(10, 10, 10, 10));
        
        JButton btnStart = new JButton(">>> MULAI SIMULASI PERTARUNGAN <<<");
        styleButton(btnStart, DARK_BG);
        btnStart.setFont(new Font("Segoe UI", Font.BOLD, 18));
        btnStart.addActionListener(e -> startBattle());
        panel.add(btnStart, BorderLayout.NORTH);
        
        logArea = new JTextArea();
        logArea.setEditable(false);
        logArea.setFont(LOG_FONT);
        logArea.setBackground(new Color(30, 30, 30)); 
        logArea.setForeground(new Color(0, 255, 0)); 
        logArea.setMargin(new Insets(10, 10, 10, 10));
        
        JScrollPane scroll = new JScrollPane(logArea);
        scroll.setBorder(BorderFactory.createLineBorder(Color.DARK_GRAY));
        panel.add(scroll, BorderLayout.CENTER);
        
        return panel;
    }

    // ========================================================================
    //                       HELPER UI METHODS (STYLING)
    // ========================================================================
    
    private void styleButton(JButton btn, Color bgColor) {
        btn.setBackground(bgColor);
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createEmptyBorder(8, 15, 8, 15));
        btn.setContentAreaFilled(false);
        btn.setOpaque(true);
    }

    private void addLabel(JPanel panel, String text, int y, GridBagConstraints gbc) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(MAIN_FONT);
        gbc.gridx = 0; gbc.gridy = y;
        panel.add(lbl, gbc);
    }

    private JTextField addLabeledInput(JPanel panel, String labelText, int y, String defaultVal, GridBagConstraints gbc) {
        addLabel(panel, labelText, y, gbc);
        JTextField txt = new JTextField(defaultVal);
        txt.setFont(MAIN_FONT);
        txt.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Color.LIGHT_GRAY),
            BorderFactory.createEmptyBorder(5, 5, 5, 5)
        ));
        gbc.gridx = 1; gbc.gridy = y;
        panel.add(txt, gbc);
        return txt;
    }

    // ========================================================================
    //                          LOGIC METHODS
    // ========================================================================

    private void setHero(boolean showMessage) {
        try {
            String name = txtHeroName.getText();
            int hp = Integer.parseInt(txtHeroHP.getText());
            int ap = Integer.parseInt(txtHeroAP.getText());
            int level = Integer.parseInt(txtHeroLevel.getText());
            
            List<Skill> oldSkills = new ArrayList<>();
            List<StatusEffect> oldEffects = new ArrayList<>();
            if (this.player != null) {
                oldSkills.addAll(this.player.getSkills());
                oldEffects.addAll(this.player.getEffect());
            }

            this.player = new Player(name, hp, ap, level, new LevelScaledStrategy(2));
            
            // Restore skills & effects
            if (!oldSkills.isEmpty()) {
                for(Skill s : oldSkills) this.player.addSkill(s);
            } else {
                // Default Skill if none
                this.player.addSkill(new HealSkill(20)); 
            }
            
            if (!oldEffects.isEmpty()) {
                for(StatusEffect e : oldEffects) this.player.addEffect(e);
            } else {
                // Default Effect
                this.player.addEffect(new Shield(10, 3));
            }
            
            refreshSkillList(); // Update tampilan list skill
            
            if (showMessage) JOptionPane.showMessageDialog(this, "Data Hero Berhasil Disimpan!", "Sukses", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception e) {
            if (showMessage) JOptionPane.showMessageDialog(this, "Input tidak valid: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // --- ENEMY LOGIC ---

    private void refreshEnemyList() {
        listModelEnemies.clear();
        for (int i = 0; i < enemies.size(); i++) {
            Character c = enemies.get(i);
            String type = (c instanceof BossMonster) ? "[BOSS]" : "[Monster]";
            listModelEnemies.addElement(String.format("%s %s (HP:%d | AP:%d)", type, c.getName(), c.getMaxHealth(), c.getAttackPower()));
        }
    }

    private void loadSelectedEnemy() {
        int index = listEnemiesUI.getSelectedIndex();
        if (index >= 0 && index < enemies.size()) {
            Character c = enemies.get(index);
            txtEnemyName.setText(c.getName());
            txtEnemyHP.setText(String.valueOf(c.getMaxHealth()));
            txtEnemyAP.setText(String.valueOf(c.getAttackPower()));
            if (c instanceof Enemy) {
                Enemy e = (Enemy) c;
                txtEnemyThreat.setText(String.valueOf(e.getThreatLevel()));
                comboEnemyType.setSelectedItem((e instanceof BossMonster) ? "Boss Monster" : "Monster Biasa");
            }
        }
    }

    private void addEnemy() {
        try {
            enemies.add(createEnemyFromForm());
            refreshEnemyList();
            clearEnemyForm();
            JOptionPane.showMessageDialog(this, "Musuh ditambahkan!");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Gagal: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void updateEnemy() {
        int index = listEnemiesUI.getSelectedIndex();
        if (index < 0) {
            JOptionPane.showMessageDialog(this, "Pilih musuh untuk diedit!", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            enemies.set(index, createEnemyFromForm());
            refreshEnemyList();
            JOptionPane.showMessageDialog(this, "Data musuh diupdate!");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Gagal update: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void deleteEnemy() {
        int index = listEnemiesUI.getSelectedIndex();
        if (index < 0) return;
        if (JOptionPane.showConfirmDialog(this, "Hapus musuh ini?", "Confirm", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
            enemies.remove(index);
            refreshEnemyList();
            clearEnemyForm();
        }
    }

    private Enemy createEnemyFromForm() {
        String type = (String) comboEnemyType.getSelectedItem();
        String name = txtEnemyName.getText();
        int hp = Integer.parseInt(txtEnemyHP.getText());
        int ap = Integer.parseInt(txtEnemyAP.getText());
        int threat = Integer.parseInt(txtEnemyThreat.getText());
        return type.equals("Boss Monster") ? 
               new BossMonster(name, hp, ap, threat, new FixedStrategy()) : 
               new Monster(name, hp, ap, threat, new FixedStrategy());
    }

    private void clearEnemyForm() {
        listEnemiesUI.clearSelection();
        txtEnemyName.setText(""); txtEnemyHP.setText("");
        txtEnemyAP.setText(""); txtEnemyThreat.setText("");
    }

    // --- SKILL LOGIC (NEW) ---

    private void refreshSkillList() {
        listModelSkills.clear();
        if (player != null) {
            for (Skill s : player.getSkills()) {
                // Tampilkan nama skill sesuai output classnya
                listModelSkills.addElement(s.name()); 
            }
        }
    }

    private void loadSelectedSkill() {
        if (player == null) return;
        int index = listSkillsUI.getSelectedIndex();
        if (index >= 0 && index < player.getSkills().size()) {
            Skill s = player.getSkills().get(index);
            
            // Parsing nama skill untuk mengambil value karena tidak ada getter
            // Format Heal: "HealSkill(+20)"
            // Format Piercing: "PiercingStrike(x1.2)"
            String rawName = s.name();
            
            if (s instanceof HealSkill) {
                comboSkillType.setSelectedItem("Heal Skill");
                txtSkillName.setText("Healing Light"); // Nama kosmetik
                try {
                    String val = rawName.substring(rawName.indexOf("+") + 1, rawName.indexOf(")"));
                    txtSkillValue.setText(val);
                } catch (Exception e) { txtSkillValue.setText("0"); }
            } else if (s instanceof PiercingStrike) {
                comboSkillType.setSelectedItem("Piercing Strike");
                txtSkillName.setText("Spear Thrust"); // Nama kosmetik
                try {
                    String val = rawName.substring(rawName.indexOf("x") + 1, rawName.indexOf(")"));
                    txtSkillValue.setText(val);
                } catch (Exception e) { txtSkillValue.setText("0"); }
            }
        }
    }

    private Skill createSkillFromForm() {
        String type = (String) comboSkillType.getSelectedItem();
        double val = Double.parseDouble(txtSkillValue.getText());
        return type.equals("Heal Skill") ? new HealSkill((int) val) : new PiercingStrike(val);
    }

    private void addSkill() {
        if (player == null) {
            JOptionPane.showMessageDialog(this, "Hero belum ada!", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        try {
            player.addSkill(createSkillFromForm());
            refreshSkillList();
            clearSkillForm();
            JOptionPane.showMessageDialog(this, "Skill dipelajari!");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Input salah: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void updateSkill() {
        if (player == null) return;
        int index = listSkillsUI.getSelectedIndex();
        if (index < 0) {
            JOptionPane.showMessageDialog(this, "Pilih skill untuk diedit!", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            // Replace skill object di list
            player.getSkills().set(index, createSkillFromForm());
            refreshSkillList();
            JOptionPane.showMessageDialog(this, "Skill diupdate!");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Gagal update: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void deleteSkill() {
        if (player == null) return;
        int index = listSkillsUI.getSelectedIndex();
        if (index < 0) {
            JOptionPane.showMessageDialog(this, "Pilih skill yang ingin dihapus!", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (JOptionPane.showConfirmDialog(this, "Lupakan skill ini?", "Confirm", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
            player.getSkills().remove(index);
            refreshSkillList();
            clearSkillForm();
        }
    }

    private void clearSkillForm() {
        listSkillsUI.clearSelection();
        txtSkillName.setText("");
        txtSkillValue.setText("");
    }

    // --- BATTLE LOGIC ---

    private void startBattle() {
        if (player == null || enemies.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Hero atau Pasukan belum siap!", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        logArea.setText(""); 
        PrintStream printStream = new PrintStream(new CustomOutputStream(logArea));
        System.setOut(printStream);
        
        new Thread(() -> {
            try {
                player.healBy(999999); 
                player.getEffect().clear(); 
                player.addEffect(new Shield(10, 3)); 

                for (Character enemy : enemies) {
                    enemy.healBy(999999); 
                    enemy.getEffect().clear();
                }

                System.out.println("==========================================");
                System.out.println("         BATTLE SIMULATION STARTED        ");
                System.out.println("==========================================");
                System.out.println("HERO: " + player.getName() + " (Level " + player.getLevel() + ")");
                System.out.println("SKILLS: " + player.getSkills());
                System.out.println("VS");
                System.out.println("ENEMIES: " + enemies.size() + " units");
                System.out.println("------------------------------------------\n");
                
                List<Character> teamA = new ArrayList<>(); teamA.add(player);
                List<Character> teamB = new ArrayList<>(enemies);
                
                Battle battle = new Battle(teamA, teamB);
                battle.run();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }).start();
    }

    public class CustomOutputStream extends OutputStream {
        private JTextArea textArea;
        public CustomOutputStream(JTextArea textArea) { this.textArea = textArea; }
        @Override
        public void write(int b) {
            textArea.append(String.valueOf((char)b));
            textArea.setCaretPosition(textArea.getDocument().getLength());
        }
    }

    public static void main(String[] args) {
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (Exception e) {
            try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); } catch (Exception ex) {}
        }
        SwingUtilities.invokeLater(() -> new GameUI().setVisible(true));
    }
}