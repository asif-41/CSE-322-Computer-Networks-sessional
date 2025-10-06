package Server;

import Objects.User;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;

public class ServerGUI extends JFrame {

    private Server server;

    private static DateTimeFormatter dtf = DateTimeFormatter.ofPattern("dd/MM/yy hh:mm a");

    private JLabel ipLabel;
    private JTextField ipInput;
    private JPanel ipPanel;

    private JLabel portLabel;
    private JTextField portInput;
    private JLabel filePortLabel;
    private JTextField filePortInput;
    private JPanel portPanel;

    private JLabel maxChunkLabel;
    private JTextField maxChunkInput;
    private JLabel minChunkLabel;
    private JTextField minChunkInput;
    private JPanel chunkPanel;

    private JLabel bufferInputLabel;
    private JTextField bufferInput;
    private JPanel bufferPanel;

    private JButton startButton;


    private FlowLayout topLayout;
    private JPanel topPanel;

    private JButton firstLabel;
    private DefaultListModel registeredUsersListModel;
    private JList registeredUsersList;
    private JScrollPane registeredScrollPanel;
    private JPanel firstPanel;

    private JButton secondLabel;
    private DefaultListModel connectedUsersListModel;
    private JList connectedUsersList;
    private JScrollPane connectedScrollPanel;
    private JPanel secondPanel;

    private JButton thirdLabel;
    private DefaultListModel fileListModel;
    private JList filesListJ;
    private JScrollPane fileListScrollPanel;
    private JPanel thirdPanel;

    private JPanel midPanel;

    private JSlider slider;
    private JLabel sliderLabel;
    private BoxLayout sliderLayout;
    private JPanel sliderPanel;

    private JLabel statusLabel;
    private JTextArea statusTextArea;
    private JScrollPane bottomScrollPane;
    private JPanel bottomPanel;


    public ServerGUI(Server server) {
        this.server = server;
        setupGUI();
    }


    private void startServer(){

        int port = 0;
        int filePort = 0;
        int minChunk = 0;
        int maxChunk = 0;
        int buffer = 0;
        boolean okay = true;

        try{
            port = Integer.parseInt(portInput.getText());
        }catch (Exception e){
            showStatus("Invalid port input");
            okay = okay & false;
        }

        try{
            filePort = Integer.parseInt(filePortInput.getText());
        }catch (Exception e){
            showStatus("Invalid file port input");
            okay = okay & false;
        }

        try{
            minChunk = Integer.parseInt(minChunkInput.getText());
        }catch (Exception e){
            showStatus("Invalid minimum chunk input");
            okay = okay & false;
        }

        try{
            maxChunk = Integer.parseInt(maxChunkInput.getText());
        }catch (Exception e){
            showStatus("Invalid port input");
            okay = okay & false;
        }

        try{
            buffer = Integer.parseInt(bufferInput.getText());
        }catch (Exception e){
            showStatus("Invalid buffer input");
            okay = okay & false;
        }

        if(port == filePort) {
            showStatus("Invalid file port input");
            okay = okay & false;
        }
        else if(minChunk > maxChunk) {
            showStatus("Invalid max chunk input");
            okay = okay & false;
        }
        else if(buffer < maxChunk) {
            showStatus("Invalid buffer input");
            okay = okay & false;
        }

        if(! okay) return;
        else {
            boolean result = server.startServer(port, filePort, minChunk, maxChunk, buffer);

            if(result) {
                showStatus("Server started.....");
                if(server.isActive()) startServerGUIChange();
            }
            else showStatus("Failed to start server");
        }

    }

    private void stopServer(){

        showStatus("Stopping server....");
        server.closeServer();
        showStatus("Server stopped.");

        startServerGUIChange();
    }

    private void startButtonClick(){
        if(! server.isActive()) startServer();
        else stopServer();
    }

    //  GUI SETUP

    private void setupGUI(){

        setupTopLayout();
        setupMidLayout();
        setupBottomLayout();

        JPanel container = new JPanel();
        container.setLayout(new BoxLayout(container, BoxLayout.Y_AXIS));

        container.add(topPanel);
        container.add(midPanel);
        container.add(bottomPanel);
        container.setBackground(Color.darkGray);

        add(container);
        setSize(650, 700);
        setTitle("Server");
        setVisible(true);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
    }

    private void setupTopLayout(){

        ipLabel = new JLabel("IP:");
        ipLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        ipLabel.setBorder(BorderFactory.createEmptyBorder(0,3,0,0));

        ipInput = new JTextField(10);
        ipInput.setEditable(false);
        ipInput.setMargin(new Insets(2,2,2,2));
        ipInput.setText(server.getIp());
        ipInput.setAlignmentX(Component.LEFT_ALIGNMENT);

        ipPanel = new JPanel();
        ipPanel.setLayout(new BoxLayout(ipPanel, BoxLayout.Y_AXIS));
        ipPanel.setBackground(Color.lightGray);

        ipPanel.add(ipLabel);
        ipPanel.add(ipInput);

        portLabel = new JLabel("Port:");
        portLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        portLabel.setBorder(BorderFactory.createEmptyBorder(0,0,0,0));

        portInput = new JTextField(4);
        portInput.setText("1234");
        portInput.setEditable(true);
        portInput.setMargin(new Insets(2,2,2,2));

        filePortLabel = new JLabel("FilePort:");
        filePortLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        filePortLabel.setBorder(BorderFactory.createEmptyBorder(0,0,0,0));

        filePortInput = new JTextField(4);
        filePortInput.setText("4321");
        filePortInput.setEditable(true);
        filePortInput.setMargin(new Insets(2,2,2,2));

        portPanel = new JPanel();
        portPanel.setLayout(new BoxLayout(portPanel, BoxLayout.Y_AXIS));
        portPanel.setBackground(Color.lightGray);

        portPanel.add(portLabel);
        portPanel.add(portInput);
        portPanel.add(filePortLabel);
        portPanel.add(filePortInput);

        minChunkLabel = new JLabel("minChunk(KB):");
        minChunkLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        minChunkLabel.setBorder(BorderFactory.createEmptyBorder(0,0,0,0));

        minChunkInput = new JTextField(4);
        minChunkInput.setText("10");
        minChunkInput.setEditable(true);
        minChunkInput.setMargin(new Insets(2,2,2,2));

        maxChunkLabel = new JLabel("maxChunk(KB):");
        maxChunkLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        maxChunkLabel.setBorder(BorderFactory.createEmptyBorder(0,0,0,0));

        maxChunkInput = new JTextField(4);
        maxChunkInput.setText("200");
        maxChunkInput.setEditable(true);
        maxChunkInput.setMargin(new Insets(2,2,2,2));

        chunkPanel = new JPanel();
        chunkPanel.setLayout(new BoxLayout(chunkPanel, BoxLayout.Y_AXIS));
        chunkPanel.setBackground(Color.lightGray);

        chunkPanel.add(minChunkLabel);
        chunkPanel.add(minChunkInput);
        chunkPanel.add(maxChunkLabel);
        chunkPanel.add(maxChunkInput);

        bufferInputLabel = new JLabel("Buffer(KB):");
        bufferInputLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        bufferInputLabel.setBorder(BorderFactory.createEmptyBorder(0,3,0,0));

        bufferInput = new JTextField(8);
        bufferInput.setText("102400");
        bufferInput.setEditable(true);
        bufferInput.setMargin(new Insets(2,2,2,2));

        bufferPanel = new JPanel();
        bufferPanel.setLayout(new BoxLayout(bufferPanel, BoxLayout.Y_AXIS));
        bufferPanel.setBackground(Color.lightGray);

        bufferPanel.add(bufferInputLabel);
        bufferPanel.add(bufferInput);

        startButton = new JButton("Start");
        startButton.setEnabled(true);
        startButton.setMargin(new Insets(5,5,5,5));
        startButton.setFont(new Font("Arial", Font.BOLD, 12));
        startButton.setPreferredSize(new Dimension(80,22));

        startButton.addActionListener(e -> startButtonClick());

        topPanel = new JPanel();
        topLayout = new FlowLayout();
        topLayout.setVgap(10);
        topLayout.setHgap(10);
        topPanel.setLayout(topLayout);

        topPanel.add(ipPanel);
        topPanel.add(portPanel);
        topPanel.add(chunkPanel);
        topPanel.add(bufferPanel);
        topPanel.add(startButton);
        topPanel.setBorder(BorderFactory.createMatteBorder(0,0,3,0, Color.black));
        topPanel.setBackground(Color.lightGray);
        topPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

    }

    private void setupMidLayout(){

        firstLabel = new JButton("Registered Users");
        firstLabel.setEnabled(false);
        firstLabel.setFont(new Font("Arial", Font.BOLD, 12));

        registeredUsersListModel = new DefaultListModel<String>();
        registeredUsersList = new JList<String>(registeredUsersListModel);
        registeredUsersList.setBackground(Color.lightGray);
        registeredUsersList.setBorder(BorderFactory.createEmptyBorder(3,3,3,0));

        registeredScrollPanel = new JScrollPane(registeredUsersList);
        registeredScrollPanel.setBorder(BorderFactory.createEmptyBorder(5,5,5,5));
        registeredScrollPanel.setBackground(Color.gray);

        firstPanel = new JPanel();
        firstPanel.setLayout(new BoxLayout(firstPanel, BoxLayout.Y_AXIS));
        firstPanel.add(firstLabel);
        firstPanel.add(registeredScrollPanel);
        firstPanel.setPreferredSize(new Dimension(180, 300));

        firstPanel.setBorder(BorderFactory.createMatteBorder(0,0,0,2, Color.black));
        firstPanel.setBackground(Color.gray);



        secondLabel = new JButton("Connected Users");
        secondLabel.setEnabled(false);
        secondLabel.setFont(new Font("Arial", Font.BOLD, 12));

        connectedUsersListModel = new DefaultListModel<String>();
        connectedUsersList = new JList<String>(connectedUsersListModel);
        connectedUsersList.setBackground(Color.lightGray);
        connectedUsersList.setBorder(BorderFactory.createEmptyBorder(3,3,3,0));

        connectedScrollPanel = new JScrollPane(connectedUsersList);
        connectedScrollPanel.setBorder(BorderFactory.createEmptyBorder(5,5,5,5));
        connectedScrollPanel.setBackground(Color.gray);

        secondPanel = new JPanel();
        secondPanel.setLayout(new BoxLayout(secondPanel, BoxLayout.Y_AXIS));
        secondPanel.add(secondLabel);
        secondPanel.add(connectedScrollPanel);

        secondPanel.setBorder(BorderFactory.createMatteBorder(0,0,0,2, Color.black));
        secondPanel.setBackground(Color.gray);
        secondPanel.setPreferredSize(new Dimension(180, 300));



        thirdLabel = new JButton("Files List");
        thirdLabel.setEnabled(false);
        thirdLabel.setFont(new Font("Arial", Font.BOLD, 12));

        fileListModel = new DefaultListModel<String>();
        filesListJ = new JList<String>(fileListModel);
        filesListJ.setBackground(Color.lightGray);
        filesListJ.setBorder(BorderFactory.createEmptyBorder(3,3,3,0));

        fileListScrollPanel = new JScrollPane(filesListJ);
        fileListScrollPanel.setBorder(BorderFactory.createEmptyBorder(5,5,5,5));
        fileListScrollPanel.setBackground(Color.gray);

        thirdPanel = new JPanel();
        thirdPanel.setLayout(new BoxLayout(thirdPanel, BoxLayout.Y_AXIS));
        thirdPanel.add(thirdLabel);
        thirdPanel.add(fileListScrollPanel);

        thirdPanel.setBackground(Color.gray);
        thirdPanel.setPreferredSize(new Dimension(250, 300));

        midPanel = new JPanel();
        midPanel.setLayout(new GridLayout());
        midPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

        midPanel.add(firstPanel);
        midPanel.add(secondPanel);
        midPanel.add(thirdPanel);

        midPanel.setBackground(Color.black);
        midPanel.setBorder(BorderFactory.createMatteBorder(3,0,3,0, Color.black));
    }

    private void setupBottomLayout(){

        slider = new JSlider(0, 100, 0);
        slider.setBackground(Color.gray);
        slider.setMinimumSize(new Dimension(650, 40));
        slider.setMaximumSize(new Dimension(650, 40));
        slider.setMajorTickSpacing(2);
        slider.setPaintTicks(true);
        slider.setEnabled(false);

        sliderLabel = new JLabel("Buffer");
        sliderLabel.setForeground(Color.BLACK);
        sliderLabel.setFont(new Font("Arial", Font.ROMAN_BASELINE, 18));
        sliderLabel.setBorder(new EmptyBorder(5,0,0,0));
        sliderLabel.setBackground(Color.red);

        sliderPanel = new JPanel();
        sliderLayout = new BoxLayout(sliderPanel, BoxLayout.Y_AXIS);
        sliderPanel.setLayout(sliderLayout);

        sliderPanel.add(sliderLabel);
        sliderPanel.add(slider);
        sliderPanel.setBackground(Color.gray);
        sliderPanel.setAlignmentX(Component.LEFT_ALIGNMENT);


        statusLabel = new JLabel("Status");
        statusLabel.setFont(new Font("Arial", Font.BOLD, 16));
        statusLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        statusLabel.setBorder(BorderFactory.createEmptyBorder(8,8,5,5));

        statusTextArea = new JTextArea("(" + dtf.format(LocalDateTime.now()) + "): " + "Welcome!\n");
        statusTextArea.setLineWrap(true);
        statusTextArea.setEditable(false);
        statusTextArea.setFont(new Font("Comic Sans Ms", Font.BOLD, 13));
        statusTextArea.setBorder(BorderFactory.createEmptyBorder(10,10,5,5));
        statusTextArea.setBackground(Color.lightGray);

        bottomScrollPane = new JScrollPane(statusTextArea);
        bottomScrollPane.setPreferredSize(new Dimension(0, 200));
        bottomScrollPane.setVerticalScrollBarPolicy(ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED);
        bottomScrollPane.setAlignmentX(Component.LEFT_ALIGNMENT);
        bottomScrollPane.setBackground(Color.gray);
        bottomScrollPane.setBorder(BorderFactory.createEmptyBorder(5,5,5,5));

        bottomPanel = new JPanel();
        bottomPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        bottomPanel.setLayout(new BoxLayout(bottomPanel, BoxLayout.Y_AXIS));
        bottomPanel.add(sliderPanel);
        bottomPanel.add(statusLabel);
        bottomPanel.add(bottomScrollPane);
        bottomPanel.setBackground(Color.gray);
        bottomPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
    }

    private void startServerGUIChange(){

        if(server.isActive()){
            ipInput.setEnabled(false);
            portInput.setEnabled(false);
            filePortInput.setEnabled(false);
            minChunkInput.setEnabled(false);
            maxChunkInput.setEnabled(false);
            bufferInput.setEnabled(false);

            startButton.setText("Stop");

            firstLabel.setEnabled(true);
            secondLabel.setEnabled(true);
            thirdLabel.setEnabled(true);

            ArrayList tempArrayList;

            tempArrayList = server.getRegisteredUsers();
            for(Object o : tempArrayList){
                User u = (User) o;
                registeredUsersListModel.addElement(String.valueOf(u.getRoll()));
            }

            tempArrayList = server.getConnectedUsers();
            for(Object o : tempArrayList){
                ServerToClient u = (ServerToClient) o;
                registeredUsersListModel.addElement(String.valueOf(u.getRoll()));
            }
        }
        else{
            ipInput.setEnabled(true);
            portInput.setEnabled(true);
            filePortInput.setEnabled(true);
            minChunkInput.setEnabled(true);
            maxChunkInput.setEnabled(true);
            bufferInput.setEnabled(true);

            startButton.setText("Start");

            firstLabel.setEnabled(false);
            secondLabel.setEnabled(false);
            thirdLabel.setEnabled(false);

            registeredUsersListModel.removeAllElements();
            connectedUsersListModel.removeAllElements();
            fileListModel.removeAllElements();
        }
    }

    public void showStatus(String s){
        statusTextArea.setText(statusTextArea.getText() + "(" + dtf.format(LocalDateTime.now()) + "): " +  s + "\n" );
    }

    //  GUI DONE


    //  GUI EXTRAS

    public void addRegisteredUser(String s){
        registeredUsersListModel.addElement(s);
    }

    public void addLoggedUser(String s){
        connectedUsersListModel.addElement(s);
    }

    public void removeConnectedUser(int k){ connectedUsersListModel.removeElementAt(k); }
}
