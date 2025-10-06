package Client;

import Objects.Message;

import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;

public class ClientGUI extends JFrame {

    private Client client;
    private static DateTimeFormatter dtf = DateTimeFormatter.ofPattern("dd/MM/yy hh:mm a");

    private String fp;

    private JTextField ipInput;
    private JTextField portInput;
    private JButton connectButton;
    private FlowLayout topLayout;
    private JPanel topPanel;

    private JTextField cmdInput;
    private JButton sendButton;
    private FlowLayout bottomLeftLayout;
    private JPanel bottomLeftPanel;

    private JLabel sliderLabel;
    private JSlider slider;
    private BoxLayout sliderLayout;
    private JPanel sliderPanel;

    private JPanel bottomPanel;


    private JTextField idInput;
    private JButton loginButton;
    private FlowLayout leftTopLayout;
    private JPanel leftTopPanel;


    private JButton leftLeftLabel;
    private DefaultListModel leftLeftListModel;
    private JList leftLeftList;
    private JScrollPane leftLeftScrollPane;
    private JPanel leftLeftPanel;


    private JButton leftRightLabel;
    private DefaultListModel leftRightListModel;
    private JList leftRightList;
    private JScrollPane leftRightScrollPane;
    private JPanel leftRightPanel;


    private JLabel statusLabel;
    private JTextArea statusTextArea;
    private JScrollPane statusTextAreaPane;
    private JPanel centerLeftPanel;

    private JButton messageButton;

    private DefaultListModel messagesListModel;
    private JList messageList;
    private JScrollPane messageScrollPane;

    private JTextField messageInput;
    private JButton requestButton;
    private JPanel requestPanel;

    private JPanel centerRightPanel;
    private JPanel centerPanel;


    BufferedImage removeIcon = null;
    BufferedImage downloadIcon = null;

    private JButton publicFilesListButton;
    private JPanel publicFilesInnerPane;
    private JScrollPane publicFilesPane;

    private JButton myPublicFilesListButton;
    private JPanel myPublicFilesInnerPane;
    private JScrollPane myPublicFilesPane;

    private JButton myPrivateFilesListButton;
    private JPanel myPrivateFilesInnerPane;
    private JScrollPane myPrivateFilesPane;

    private JButton downloadFilesListButton;
    private JPanel myDownloadedFilesInnerPane;
    private JScrollPane downloadedFilesPane;

    private JButton queueFilesListButton;
    private JPanel queueInnerPane;
    private JScrollPane queuePane;

    private JButton requestFilesListButton;
    private JPanel requestInnerPane;
    private JScrollPane requestPane;

    private JPanel filesLeftPanel;
    private JPanel filesRightPanel;

    private JPanel filesPane;




    private String[] uploadFileOptions = new String[]{"private", "public"};
    private JComboBox uploadFileOptionsBox;

    private JButton chooseButton;
    private JButton uploadButton;
    private JPanel uploadPane;

    private JLabel uploadFileStatus;
    private JButton uploadFileStatusClear;
    private JPanel uploadFileStatusPane;

    private JPanel rightPanel;

    private GridLayout leftBottomLayout;
    private JPanel leftBottomPanel;

    private BorderLayout leftLayout;
    private JPanel leftPanel;

    private Container container;

    public ClientGUI(Client client){
        this.client = client;
        fp = "";
        setupGUI();
    }

    //  GUI

    private void setupGUI() {
        setLayout(new BorderLayout());

        try{
            removeIcon = ImageIO.read(new File("././images/close.png"));
            downloadIcon = ImageIO.read(new File("././images/download.png"));
        }catch (Exception e){
            System.out.println("image not found");
        }

        setupTopLayout();
        setupMidLayout();
        setupBottomLayout();

        container = getContentPane();
        container.add(topPanel, BorderLayout.NORTH);
        container.add(bottomPanel, BorderLayout.SOUTH);
        container.add(leftPanel, BorderLayout.LINE_START);
        container.add(centerPanel, BorderLayout.CENTER);
        container.add(rightPanel, BorderLayout.LINE_END);

        setSize(1400, 700);
        setTitle("Client");
        setVisible(true);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
    }



    //  TOP LAYOUT

    private void setupTopLayout(){
        ipInput = new JTextField(15);
        ipInput.setText(client.getTempIp());
        ipInput.setEditable(true);
        ipInput.setMargin(new Insets(2,2,2,2));

        portInput = new JTextField(6);
        portInput.setText(client.getTempPort());
        portInput.setEditable(true);
        portInput.setMargin(new Insets(2,2,2,2));

        connectButton = new JButton("Connect");
        connectButton.setEnabled(true);
        connectButton.setMargin(new Insets(5,5,5,5));
        connectButton.setFont(new Font("Arial", Font.BOLD, 12));
        connectButton.setPreferredSize(new Dimension(80,22));

        connectButton.addActionListener(e -> validateConnectionRequest());

        topPanel = new JPanel();
        topLayout = new FlowLayout();
        topLayout.setVgap(10);
        topLayout.setHgap(10);
        topPanel.setLayout(topLayout);

        topPanel.add(ipInput);
        topPanel.add(portInput);
        topPanel.add(connectButton);
        topPanel.setBorder(BorderFactory.createMatteBorder(0,0,3,0, Color.black));
        topPanel.setBackground(Color.lightGray);
    }

    public void connectRequestGUIAction(){
        if(! client.isConnected()){
            ipInput.setEditable(true);
            portInput.setEditable(true);
            connectButton.setText("Connect");
            connectButton.setPreferredSize(new Dimension(80,22));
            cmdInput.setEditable(false);
            cmdInput.setText("");
            sendButton.setEnabled(false);
            slider.setValue(0);
            sliderLabel.setText("IDLE");

            loginRequestGUIAction();
            idInput.setEditable(false);
            loginButton.setEnabled(false);
        }
        else{
            ipInput.setEditable(false);
            portInput.setEditable(false);
            connectButton.setText("DisConnect");
            connectButton.setPreferredSize(new Dimension(120,22));
            cmdInput.setEditable(true);
            cmdInput.setText("");
            sendButton.setEnabled(true);
            slider.setValue(0);
            sliderLabel.setText("IDLE");

            idInput.setEditable(true);
            loginButton.setEnabled(true);
        }
    }

    //  TOP LAYOUT DONE




    //  MID LAYOUT

    private void setupMidLayout(){
        setupMidLeftLayout();
        setupMidCenterLayout();
        setupMidRightLayout();
    }

    private void setupMidLeftLayout(){

        idInput = new JTextField(15);
        idInput.setEditable(false);
        idInput.setMargin(new Insets(2,2,2,2));

        loginButton = new JButton("Login");
        loginButton.setEnabled(false);
        loginButton.setMargin(new Insets(5,5,5,5));
        loginButton.setFont(new Font("Arial", Font.BOLD, 12));
        loginButton.setPreferredSize(new Dimension(60,22));

        loginButton.addActionListener(e -> validateLoginRequest());

        leftTopLayout = new FlowLayout();
        leftTopLayout.setHgap(5);

        leftTopPanel = new JPanel();
        leftTopPanel.setLayout(leftTopLayout);

        leftTopPanel.add(idInput);
        leftTopPanel.add(loginButton);
        leftTopPanel.setBorder(BorderFactory.createMatteBorder(0,0,4,0, Color.black));
        leftTopPanel.setBackground(Color.gray);


        leftLeftLabel = new JButton("Registered Users");
        leftLeftLabel.setEnabled(false);
        leftLeftLabel.setFont(new Font("Arial", Font.BOLD, 12));

        leftLeftListModel = new DefaultListModel<String>();
        leftLeftList = new JList<String>(leftLeftListModel);
        leftLeftList.setBackground(Color.lightGray);
        leftLeftList.setBorder(BorderFactory.createEmptyBorder(3,3,3,0));

        leftLeftScrollPane = new JScrollPane(leftLeftList);
        leftLeftScrollPane.setBorder(BorderFactory.createEmptyBorder(5,5,5,5));
        leftLeftScrollPane.setBackground(Color.gray);
        leftLeftScrollPane.setPreferredSize(new Dimension(50, 0));

        leftLeftPanel = new JPanel();
        leftLeftPanel.setLayout(new BoxLayout(leftLeftPanel, BoxLayout.Y_AXIS));
        leftLeftPanel.add(leftLeftLabel);
        leftLeftPanel.add(leftLeftScrollPane);

        leftLeftPanel.setBorder(BorderFactory.createMatteBorder(0,0,0,2, Color.black));
        leftLeftPanel.setBackground(Color.gray);


        leftRightLabel = new JButton("Connected Users");
        leftRightLabel.setEnabled(false);
        leftRightLabel.setFont(new Font("Arial", Font.BOLD, 12));

        leftRightListModel = new DefaultListModel<String>();
        leftRightList = new JList<String>(leftRightListModel);
        leftRightList.setBackground(Color.lightGray);
        leftRightList.setBorder(BorderFactory.createEmptyBorder(3,3,3,0));

        leftRightScrollPane = new JScrollPane(leftRightList);
        leftRightScrollPane.setBorder(BorderFactory.createEmptyBorder(5,5,5,5));
        leftRightScrollPane.setBackground(Color.gray);
        leftRightScrollPane.setPreferredSize(new Dimension(50, 0));

        leftRightPanel = new JPanel();
        leftRightPanel.setLayout(new BoxLayout(leftRightPanel, BoxLayout.Y_AXIS));
        leftRightPanel.add(leftRightLabel);
        leftRightPanel.add(leftRightScrollPane);

        leftRightPanel.setBackground(Color.gray);


        leftBottomLayout = new GridLayout();
        leftBottomPanel = new JPanel();
        leftBottomPanel.setLayout(leftBottomLayout);
        leftBottomPanel.setBackground(Color.gray);

        leftBottomPanel.add(leftLeftPanel);
        leftBottomPanel.add(leftRightPanel);


        leftLayout = new BorderLayout();
        leftLayout.setVgap(3);
        leftPanel = new JPanel();
        leftPanel.setLayout(leftLayout);

        leftPanel.add(leftTopPanel, BorderLayout.NORTH);
        leftPanel.add(leftBottomPanel, BorderLayout.CENTER);
        leftPanel.setBorder(BorderFactory.createMatteBorder(0,0,0,3, Color.black));
        leftPanel.setBackground(Color.gray);
    }

    private void setupMidCenterLayout(){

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

        statusTextAreaPane = new JScrollPane(statusTextArea);
        statusTextAreaPane.setPreferredSize(new Dimension(400, 0));
        statusTextAreaPane.setVerticalScrollBarPolicy(ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED);
        statusTextAreaPane.setAlignmentX(Component.LEFT_ALIGNMENT);
        statusTextAreaPane.setBackground(Color.gray);
        statusTextAreaPane.setBorder(BorderFactory.createEmptyBorder(5,5,5,5));

        centerLeftPanel = new JPanel();
        centerLeftPanel.setLayout(new BoxLayout(centerLeftPanel, BoxLayout.Y_AXIS));
        centerLeftPanel.add(statusLabel);
        centerLeftPanel.add(statusTextAreaPane);
        centerLeftPanel.setBackground(Color.gray);


        messageButton = new JButton("Unread(0)");
        messageButton.setEnabled(false);
        messageButton.setFont(new Font("Arial", Font.BOLD, 15));
        messageButton.setAlignmentX(Component.LEFT_ALIGNMENT);
        messageButton.setBorder(BorderFactory.createEmptyBorder(8,8,5,5));

        messageButton.addActionListener(e -> client.showUnreadMessages());

        messagesListModel = new DefaultListModel<String>();
        messageList = new JList<String>(messagesListModel);
        messageList.setBackground(Color.lightGray);
        messageList.setBorder(BorderFactory.createEmptyBorder(3,3,3,0));

        messageScrollPane = new JScrollPane(messageList);
        messageScrollPane.setBorder(BorderFactory.createEmptyBorder(5,5,5,5));
        messageScrollPane.setBackground(Color.gray);
        messageScrollPane.setPreferredSize(new Dimension(200, 300));

        messageInput = new JTextField(22);
        messageInput.setEditable(false);
        messageInput.setEnabled(false);
        messageInput.setMargin(new Insets(2,2,2,2));

        requestButton = new JButton("Request");
        requestButton.setEnabled(false);
        requestButton.setFont(new Font("Arial", Font.BOLD, 12));

        requestButton.addActionListener(e -> validateRequest());

        requestPanel = new JPanel();
        requestPanel.setLayout(new FlowLayout(FlowLayout.LEFT));
        requestPanel.add(messageInput);
        requestPanel.add(requestButton);
        requestPanel.setBackground(Color.gray);
        requestPanel.setPreferredSize(new Dimension(200, 0));

        centerRightPanel = new JPanel();
        centerRightPanel.setLayout(new BoxLayout(centerRightPanel, BoxLayout.Y_AXIS));
        centerRightPanel.add(messageButton);
        centerRightPanel.add(messageScrollPane);
        centerRightPanel.add(requestPanel);
        centerRightPanel.setBackground(Color.gray);

        centerPanel = new JPanel();
        centerPanel.setLayout(new BoxLayout(centerPanel, BoxLayout.X_AXIS));

        centerPanel.add(centerLeftPanel);
        centerPanel.add(centerRightPanel);
        centerPanel.setBorder(BorderFactory.createMatteBorder(0,0,0,3, Color.black));
        centerPanel.setBackground(Color.gray);
    }

    private void setupMidRightLayout(){

        downloadFilesListButton = new JButton("Downloaded Files");
        downloadFilesListButton.setEnabled(false);
        downloadFilesListButton.setBackground(Color.lightGray);
        downloadFilesListButton.setFont(new Font("Arial", Font.BOLD, 12));

        myDownloadedFilesInnerPane = new JPanel();
        myDownloadedFilesInnerPane.setBackground(Color.lightGray);
        myDownloadedFilesInnerPane.setLayout(new BoxLayout(myDownloadedFilesInnerPane, BoxLayout.Y_AXIS));
        downloadedFilesPane = new JScrollPane(myDownloadedFilesInnerPane);

        queueFilesListButton = new JButton("Queued Files");
        queueFilesListButton.setEnabled(false);
        queueFilesListButton.setBackground(Color.lightGray);
        queueFilesListButton.setFont(new Font("Arial", Font.BOLD, 12));

        queueInnerPane = new JPanel();
        queueInnerPane.setBackground(Color.lightGray);
        queueInnerPane.setLayout(new BoxLayout(queueInnerPane, BoxLayout.Y_AXIS));
        queuePane = new JScrollPane(queueInnerPane);

        requestFilesListButton = new JButton("Requested Files");
        requestFilesListButton.setEnabled(false);
        requestFilesListButton.setBackground(Color.lightGray);
        requestFilesListButton.setFont(new Font("Arial", Font.BOLD, 12));

        requestInnerPane = new JPanel();
        requestInnerPane.setBackground(Color.lightGray);
        requestInnerPane.setLayout(new BoxLayout(requestInnerPane, BoxLayout.Y_AXIS));
        requestPane = new JScrollPane(requestInnerPane);

        filesLeftPanel = new JPanel();
        filesLeftPanel.setPreferredSize(new Dimension(150,0));
        filesLeftPanel.setLayout(new BoxLayout(filesLeftPanel, BoxLayout.Y_AXIS));
        filesLeftPanel.add(downloadFilesListButton);
        filesLeftPanel.add(downloadedFilesPane);
        filesLeftPanel.add(queueFilesListButton);
        filesLeftPanel.add(queuePane);
        filesLeftPanel.add(requestFilesListButton);
        filesLeftPanel.add(requestPane);

        filesLeftPanel.setBackground(Color.darkGray);
        filesLeftPanel.setBorder(BorderFactory.createMatteBorder(0,0,0,2, Color.black));

        publicFilesListButton = new JButton("Public Files");
        publicFilesListButton.setEnabled(false);
        publicFilesListButton.setBackground(Color.lightGray);
        publicFilesListButton.setFont(new Font("Arial", Font.BOLD, 12));

        publicFilesInnerPane = new JPanel();
        publicFilesInnerPane.setBackground(Color.lightGray);
        publicFilesInnerPane.setLayout(new BoxLayout(publicFilesInnerPane, BoxLayout.Y_AXIS));
        publicFilesPane = new JScrollPane(publicFilesInnerPane);
        publicFilesPane.setPreferredSize(new Dimension(150, 250));


        myPublicFilesListButton = new JButton("My Public Files");
        myPublicFilesListButton.setEnabled(false);
        myPublicFilesListButton.setBackground(Color.lightGray);
        myPublicFilesListButton.setFont(new Font("Arial", Font.BOLD, 12));

        myPublicFilesInnerPane = new JPanel();
        myPublicFilesInnerPane.setBackground(Color.lightGray);
        myPublicFilesInnerPane.setLayout(new BoxLayout(myPublicFilesInnerPane, BoxLayout.Y_AXIS));
        myPublicFilesPane = new JScrollPane(myPublicFilesInnerPane);
        myPublicFilesPane.setPreferredSize(new Dimension(150, 150));


        myPrivateFilesListButton = new JButton("My Private Files");
        myPrivateFilesListButton.setEnabled(false);
        myPrivateFilesListButton.setBackground(Color.lightGray);
        myPrivateFilesListButton.setFont(new Font("Arial", Font.BOLD, 12));

        myPrivateFilesInnerPane = new JPanel();
        myPrivateFilesInnerPane.setBackground(Color.lightGray);
        myPrivateFilesInnerPane.setLayout(new BoxLayout(myPrivateFilesInnerPane, BoxLayout.Y_AXIS));
        myPrivateFilesPane = new JScrollPane(myPrivateFilesInnerPane);
        myPrivateFilesPane.setPreferredSize(new Dimension(150, 150));

        filesRightPanel = new JPanel();
        filesRightPanel.setPreferredSize(new Dimension(150,0));
        filesRightPanel.setLayout(new BoxLayout(filesRightPanel, BoxLayout.Y_AXIS));
        filesRightPanel.add(publicFilesListButton);
        filesRightPanel.add(publicFilesPane);
        filesRightPanel.add(myPublicFilesListButton);
        filesRightPanel.add(myPublicFilesPane);
        filesRightPanel.add(myPrivateFilesListButton);
        filesRightPanel.add(myPrivateFilesPane);

        filesRightPanel.setBackground(Color.darkGray);

        filesPane = new JPanel();
        filesPane.setPreferredSize(new Dimension(300, 550));
        filesPane.setLayout(new BoxLayout(filesPane, BoxLayout.X_AXIS));
        filesPane.add(filesLeftPanel);
        filesPane.add(filesRightPanel);

        filesPane.setBackground(Color.darkGray);


        uploadFileOptionsBox = new JComboBox<String>(uploadFileOptions);
        uploadFileOptionsBox.setEnabled(false);
        uploadFileOptionsBox.setSelectedIndex(0);
        uploadFileOptionsBox.setPreferredSize(new Dimension(160, 20));

        chooseButton = new JButton("...");
        chooseButton.setEnabled(false);
        chooseButton.setMargin(new Insets(2,2,2,2));
        chooseButton.setFont(new Font("Arial", Font.BOLD, 12));

        chooseButton.addActionListener(e -> fileChooser());

        uploadButton = new JButton("upload");
        uploadButton.setEnabled(false);
        uploadButton.setMargin(new Insets(2,2,2,2));
        uploadButton.setFont(new Font("Arial", Font.BOLD, 12));
        uploadButton.setPreferredSize(new Dimension(60, 25));

        uploadButton.addActionListener(e -> { client.tryToUpload(fp, uploadFileOptionsBox.getSelectedIndex()); });

        uploadPane = new JPanel();
        uploadPane.setLayout(new FlowLayout(FlowLayout.RIGHT));
        uploadPane.add(uploadFileOptionsBox);
        uploadPane.add(chooseButton);
        uploadPane.add(uploadButton);

        uploadPane.setBackground(Color.gray);
        uploadPane.setBorder(BorderFactory.createMatteBorder(2,0,0,0, Color.black));

        uploadFileStatus = new JLabel("File: ");
        uploadFileStatus.setBackground(Color.gray);
        uploadFileStatus.setForeground(Color.white);
        uploadFileStatus.setFont(new Font("Comic Sans MS", Font.BOLD, 16));
        uploadFileStatus.setPreferredSize(new Dimension(250, 25));

        uploadFileStatusClear = new JButton("clear");
        uploadFileStatusClear.setEnabled(false);
        uploadFileStatusClear.setMargin(new Insets(2,2,2,2));
        uploadFileStatusClear.setFont(new Font("Arial", Font.BOLD, 12));
        uploadFileStatusClear.setPreferredSize(new Dimension(55, 25));

        uploadFileStatusClear.addActionListener(e -> {
            uploadFileStatus.setText("File: ");
            fp = "";
            uploadFileStatusClear.setEnabled(false);
            uploadButton.setEnabled(false);
        });

        uploadFileStatusPane = new JPanel();
        uploadFileStatusPane.setLayout(new FlowLayout(FlowLayout.RIGHT));
        uploadFileStatusPane.add(uploadFileStatus);
        uploadFileStatusPane.add(uploadFileStatusClear);

        uploadFileStatusPane.setBackground(Color.gray);

        rightPanel = new JPanel();
        rightPanel.setLayout(new BoxLayout(rightPanel, BoxLayout.Y_AXIS));

        rightPanel.add(filesPane);
        rightPanel.add(uploadPane);
        rightPanel.add(uploadFileStatusPane);

        rightPanel.setPreferredSize(new Dimension(350, 0));
        rightPanel.setBorder(BorderFactory.createMatteBorder(0,0,0,3, Color.black));
        rightPanel.setBackground(Color.gray);
    }

    public void unreadClickGUIAction(){
        if(! client.isShowingUnreadMessages()){
            client.setShowingUnreadMessages(true);
            messageButton.setText("Clear");

            ArrayList tempArrayList = client.getUser().getUnreadMessages();
            for(int i=0; i<tempArrayList.size(); i++) {
                messagesListModel.addElement(tempArrayList.get(i).toString());
                System.out.println(tempArrayList.get(i).toString());
            }
        }
        else{
            messageButton.setEnabled(false);
            messageButton.setText("Unread(0)");
            messagesListModel.removeAllElements();
            client.setShowingUnreadMessages(false);
        }
    }

    public void appendUnreadMessage(Message m){

        String s = messageButton.getText();
        String[] ss = s.split("\\(");

        if(ss.length == 1) messageButton.setText("Clear(1)");
        else{
            int k = Integer.valueOf(ss[1].substring(0,ss[1].length()-1));
            messageButton.setText("Clear(" + ++k + ")");
        }

        System.out.println("ekhane ashe!");
        System.out.println(client.getUser().getAllMessages().size());

        messagesListModel.addElement(m.toString());
    }

    private JPanel fileUnitPane(String str, boolean dbutton, boolean cbutton){

        JLabel label = new JLabel(str);

        JButton db = new JButton(new ImageIcon(downloadIcon));
        db.setPreferredSize(new Dimension(18,18));

        JButton rm = new JButton(new ImageIcon(removeIcon));
        rm.setPreferredSize(new Dimension(18,18));
        rm.setBorder(BorderFactory.createEmptyBorder(0,2,0,0));

        JPanel temp = new JPanel();
        temp.setLayout(new BoxLayout(temp, BoxLayout.X_AXIS));
        temp.setBorder(BorderFactory.createEmptyBorder(1,4,1,2));

        temp.setBackground(Color.lightGray);
        temp.add(label);
        temp.add(Box.createHorizontalGlue());
        if(dbutton) temp.add(db);
        if(cbutton) temp.add(rm);

        return temp;
    }

    private void updateFilePanels(boolean action){

        if(!action){
            myPrivateFilesInnerPane.removeAll();
            myPrivateFilesInnerPane.setBackground(Color.lightGray);
            myDownloadedFilesInnerPane.removeAll();
            myDownloadedFilesInnerPane.setBackground(Color.lightGray);
            queueInnerPane.removeAll();
            queueInnerPane.setBackground(Color.lightGray);
            requestInnerPane.removeAll();
            requestInnerPane.setBackground(Color.lightGray);
            publicFilesInnerPane.removeAll();
            publicFilesInnerPane.setBackground(Color.lightGray);
            myPublicFilesInnerPane.removeAll();
            myPublicFilesInnerPane.setBackground(Color.lightGray);
        }
        else{
//            ArrayList tempArrayList1 = client.getMyPrivateFiles();
//            for(int i=0; i<tempArrayList1.size(); i++)
//                myPrivateFilesInnerPane.add(fileUnitPane(tempArrayList1.get(i).toString(), true, true));
//
//            ArrayList tempArrayList2 = client.getMyPublicFiles();
//            for(int i=0; i<tempArrayList2.size(); i++)
//                myPublicFilesInnerPane.add(fileUnitPane(tempArrayList2.get(i).toString(), true, true));
//
//            ArrayList tempArrayList3 = client.getPublicFiles();
//            for(int i=0; i<tempArrayList3.size(); i++)
//                publicFilesInnerPane.add(fileUnitPane(tempArrayList3.get(i).toString(), true, false));
//
//            ArrayList tempArrayList4 = client.getDownloadedFiles();
//            for(int i=0; i<tempArrayList4.size(); i++)
//                myDownloadedFilesInnerPane.add(fileUnitPane(tempArrayList4.get(i).toString(), false, true));
//
//            ArrayList tempArrayList5 = client.getQueueFiles();
//            for(int i=0; i<tempArrayList5.size(); i++)
//                queueInnerPane.add(fileUnitPane(tempArrayList5.get(i).toString(), false, true));
//
//            ArrayList tempArrayList6 = client.getRequestedFiles();
//            for(int i=0; i<tempArrayList6.size(); i++)
//                requestInnerPane.add(fileUnitPane(tempArrayList6.get(i).toString(), false, false));
        }
    }

    public void loginRequestGUIAction(){
        if(! client.isLoggedIn()){
            idInput.setEditable(true);
            idInput.setText("");
            loginButton.setText("Login");
            leftLeftLabel.setEnabled(false);
            leftRightLabel.setEnabled(false);

            messageButton.setEnabled(false);
            messageButton.setText("Unread(0)");
            messagesListModel.removeAllElements();
            leftLeftListModel.removeAllElements();
            leftRightListModel.removeAllElements();

            messageInput.setText("");
            messageInput.setEnabled(false);
            messageInput.setEditable(false);
            requestButton.setEnabled(false);

            uploadFileStatus.setText("File: ");
            uploadFileOptionsBox.setEnabled(false);
            chooseButton.setEnabled(false);
            uploadButton.setEnabled(false);
            uploadFileStatusClear.setEnabled(false);

            updateFilePanels(false);
            publicFilesListButton.setEnabled(false);
            myPublicFilesListButton.setEnabled(false);
            myPrivateFilesListButton.setEnabled(false);
            downloadFilesListButton.setEnabled(false);
            queueFilesListButton.setEnabled(false);
            requestFilesListButton.setEnabled(false);

            showStatus("Successfully logged out.");
        }
        else{
            idInput.setEditable(false);
            loginButton.setText("Logout");
            leftLeftLabel.setEnabled(true);
            leftRightLabel.setEnabled(true);

//            if(client.getUnreadMessages().size() == 0) messageButton.setEnabled(false);
//            else messageButton.setEnabled(true);

//            messageButton.setText("Unread("+ client.getUnreadMessages().size() + ")");

            ArrayList tempArrayList = client.getRegisteredUsers();
            for(Object id : tempArrayList) leftLeftListModel.addElement((String) id);

            tempArrayList = client.getConnectedUsers();
            for(Object id : tempArrayList) leftRightListModel.addElement((String) id);

            messageInput.setText("");
            messageInput.setEditable(true);
            messageInput.setEnabled(true);
            requestButton.setEnabled(true);

            uploadFileStatus.setText("File: ");
            uploadFileOptionsBox.setEnabled(true);
            chooseButton.setEnabled(true);

            updateFilePanels(true);
            publicFilesListButton.setEnabled(true);
            myPublicFilesListButton.setEnabled(true);
            myPrivateFilesListButton.setEnabled(true);
            downloadFilesListButton.setEnabled(true);
            queueFilesListButton.setEnabled(true);
            requestFilesListButton.setEnabled(true);
        }
    }

    private void fileChooser(){

        JFileChooser fc = new JFileChooser();
        int r = fc.showOpenDialog(null);

        if(r == JFileChooser.APPROVE_OPTION) {
            fp = fc.getSelectedFile().getAbsolutePath();
            uploadFileStatus.setText("File:  " + fc.getSelectedFile().getName());
            uploadFileStatusClear.setEnabled(true);
            uploadButton.setEnabled(true);
        }
        else {
            uploadFileStatus.setText("File: ");
            fp = "";
            uploadFileStatusClear.setEnabled(false);
            uploadButton.setEnabled(false);
        }
    }

    public void uploadClickGUIAction(){
        uploadFileStatus.setText("File: ");
        uploadFileOptionsBox.setSelectedIndex(0);
        uploadFileStatusClear.setEnabled(false);
        uploadButton.setEnabled(false);
    }

    public void showStatus(String s){
        statusTextArea.setText(statusTextArea.getText() + "(" + dtf.format(LocalDateTime.now()) + "): " +  s + "\n" );
    }

    //  MID LAYOUT DONE

    private void setupBottomLayout(){

        cmdInput = new JTextField(45);
        cmdInput.setEditable(false);
        cmdInput.setMargin(new Insets(2,2,2,2));

        sendButton = new JButton("Send");
        sendButton.setEnabled(false);
        sendButton.setFont(new Font("Arial", Font.BOLD, 12));

        slider = new JSlider(0, 100, 0);
        slider.setBackground(Color.gray);
        slider.setMinimumSize(new Dimension(130, 40));
        slider.setMaximumSize(new Dimension(200, 40));
        slider.setMajorTickSpacing(10);
        slider.setPaintTicks(true);
        slider.setEnabled(false);

        sliderLabel = new JLabel("IDLE");
        sliderLabel.setForeground(Color.white);
        sliderLabel.setFont(new Font("Arial", Font.ROMAN_BASELINE, 12));
        sliderLabel.setBorder(new EmptyBorder(0,5,0,0));
        sliderLabel.setBackground(Color.red);

        sliderPanel = new JPanel();
        sliderLayout = new BoxLayout(sliderPanel, BoxLayout.Y_AXIS);
        sliderPanel.setLayout(sliderLayout);

        sliderPanel.add(slider);
        sliderPanel.add(sliderLabel);
        sliderPanel.setBackground(Color.gray);

        bottomLeftLayout = new FlowLayout(FlowLayout.RIGHT);
        bottomLeftLayout.setVgap(10);
        bottomLeftLayout.setHgap(15);

        bottomLeftPanel = new JPanel();
        bottomLeftPanel.setLayout(bottomLeftLayout);

        bottomLeftPanel.add(cmdInput);
        bottomLeftPanel.add(sendButton);
        bottomLeftPanel.setBackground(Color.gray);

        bottomPanel = new JPanel();
        bottomPanel.setLayout(new BoxLayout(bottomPanel, BoxLayout.X_AXIS));

        bottomPanel.add(bottomLeftPanel);
        bottomPanel.add(sliderPanel);
        bottomPanel.setBorder(BorderFactory.createMatteBorder(3,0,3,0, Color.black));
        bottomPanel.setBackground(Color.gray);
    }

    //  GUI DONE









    //=========================================================================================================
    //
    //          OTHER GUI EDITS
    //
    //=========================================================================================================

    public void clearLogin(){
        idInput.setText("");
    }

    public void addRegisteredUser(String s){
        leftLeftListModel.addElement(s);
    }

    public void addLoggedUser(String s){
        leftRightListModel.addElement(s);
    }

    public void removeConnectedUser(int k){ leftRightListModel.removeElementAt(k); }

    public void addUnreadMessage(int k){
        messageButton.setText("Unread(" + String.valueOf(k) + ")");
        messageButton.setEnabled(true);
    }

    //  VALIDATIONS

    private void validateConnectionRequest(){

        if(client.isConnected()) client.connectButtonClick(null, -1);
        else{

            int k = -1;

            try{
                k = Integer.parseInt(portInput.getText());
            }catch (Exception e){
                showStatus("Invalid port input");
                return;
            }
            client.connectButtonClick(ipInput.getText(), k);
        }
    }

    private void validateLoginRequest(){

        if(client.isLoggedIn()) client.loginButtonClick(-1);
        else{
            int k = -1;
            try{
                k = Integer.parseInt(idInput.getText());
            }catch (Exception e){
                showStatus("Invalid login input");
                return;
            }
            client.loginButtonClick(k);
        }
    }

    private void validateRequest(){
        if(messageInput.getText().equals("")) showStatus("Invalid file name!");
        else {
            client.sendFileRequest(messageInput.getText());
            messageInput.setText("");
        }
    }



}
