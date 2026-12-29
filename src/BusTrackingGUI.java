import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

/**
 * BusTrackingGUI.java
 * Main Java Swing desktop dashboard for the Intelligent Bus Arrival Time Prediction System.
 *
 * Uses a clean Dark Blue, White, and Light Blue transportation dashboard theme
 * with custom Java2D vector icons, rounded cards, live route visualization,
 * simulated bus tracking controls, and dynamic ETA prediction results.
 */
@SuppressWarnings("serial")
public class BusTrackingGUI extends JFrame implements BusSimulation.SimulationListener {

    // ---- Color Palette (Dark Blue + White + Light Blue) ----
    private static final Color NAVY_DARK = new Color(11, 37, 69);        // #0B2545
    private static final Color NAVY_MID = new Color(19, 64, 116);        // #134074
    private static final Color NAVY_HOVER = new Color(26, 78, 138);      // #1A4E8A
    private static final Color PRIMARY_BLUE = new Color(29, 78, 216);    // #1D4ED8
    private static final Color ROYAL_BLUE = new Color(3, 105, 161);      // #0369A1
    private static final Color SKY_ACCENT = new Color(56, 189, 248);     // #38BDF8
    private static final Color SKY_LIGHT = new Color(224, 242, 254);     // #E0F2FE
    private static final Color LIGHT_BLUE_BG = new Color(235, 245, 255); // #EBF5FF
    private static final Color LIGHT_BLUE_BORDER = new Color(186, 217, 248);

    private static final Color CANVAS_BG = new Color(241, 245, 249);     // #F1F5F9
    private static final Color CARD_BG = Color.WHITE;
    private static final Color CARD_BORDER = new Color(216, 226, 238);
    private static final Color TEXT_PRIMARY = new Color(15, 23, 42);     // #0F172A
    private static final Color TEXT_SECONDARY = new Color(71, 85, 105);  // #475569
    private static final Color TEXT_MUTED = new Color(100, 116, 139);    // #64748B

    private static final Color GREEN = new Color(21, 128, 61);
    private static final Color GREEN_BG = new Color(220, 252, 231);
    private static final Color AMBER = new Color(180, 83, 9);
    private static final Color AMBER_BG = new Color(254, 243, 199);
    private static final Color RED = new Color(185, 28, 28);
    private static final Color RED_BG = new Color(254, 226, 226);

    // ---- Typography ----
    private static final String FONT_FAMILY = chooseFontFamily();
    private static final Font FONT_TITLE = new Font(FONT_FAMILY, Font.BOLD, 18);
    private static final Font FONT_HERO = new Font(FONT_FAMILY, Font.BOLD, 21);
    private static final Font FONT_SECTION = new Font(FONT_FAMILY, Font.BOLD, 14);
    private static final Font FONT_CARD_TITLE = new Font(FONT_FAMILY, Font.BOLD, 13);
    private static final Font FONT_BODY = new Font(FONT_FAMILY, Font.PLAIN, 12);
    private static final Font FONT_BODY_BOLD = new Font(FONT_FAMILY, Font.BOLD, 12);
    private static final Font FONT_SMALL = new Font(FONT_FAMILY, Font.PLAIN, 11);
    private static final Font FONT_SMALL_BOLD = new Font(FONT_FAMILY, Font.BOLD, 11);
    private static final Font FONT_KPI = new Font(FONT_FAMILY, Font.BOLD, 23);
    private static final Font FONT_ETA = new Font(FONT_FAMILY, Font.BOLD, 28);

    // ---- Page Keys ----
    private static final String PAGE_DASHBOARD = "DASHBOARD";
    private static final String PAGE_PREDICTION = "PREDICTION";
    private static final String PAGE_ROUTES = "ROUTES";
    private static final String PAGE_ABOUT = "ABOUT";

    private static final DateTimeFormatter HEADER_CLOCK_FMT = DateTimeFormatter.ofPattern("hh:mm:ss a");

    // ---- Domain Objects ----
    private final List<Bus> buses;
    private final ArrivalPredictor predictor;
    private final BusSimulation simulation;
    private ArrivalPredictor.TrafficCondition selectedTraffic = ArrivalPredictor.TrafficCondition.MODERATE;
    private boolean hasPrediction = false;
    private boolean predictionStale = false;
    private boolean updatingCombos = false;

    // ---- Layout / Navigation ----
    private CardLayout cardLayout;
    private JPanel contentCards;
    private JLabel headerTitleLabel;
    private JLabel headerSubtitleLabel;
    private JLabel clockLabel;
    private StatusBadge headerTrackingBadge;
    private NavButton navDashboard;
    private NavButton navPrediction;
    private NavButton navRoutes;
    private NavButton navAbout;
    private Timer clockTimer;

    // ---- Dashboard Components ----
    private JLabel kpiTotalBusesVal;
    private JLabel kpiRoutesVal;
    private JLabel kpiTrackingVal;
    private JLabel kpiTrackingSub;
    private JLabel kpiTrafficVal;
    private JLabel kpiTrafficSub;
    private final List<FleetRowRefs> fleetRows = new ArrayList<>();

    // ---- Live Prediction Controls ----
    private JComboBox<Bus> busComboBox;
    private JComboBox<BusStop> destinationComboBox;
    private JTextField baseSpeedField;
    private JLabel busMetaRouteLabel;
    private JLabel busMetaDriverLabel;
    private JLabel busMetaStopsLabel;
    private JLabel effectiveSpeedPreviewLabel;
    private TrafficOptionButton trafficLowBtn;
    private TrafficOptionButton trafficModBtn;
    private TrafficOptionButton trafficHeavyBtn;
    private StyledButton predictButton;
    private StyledButton startSimButton;
    private StyledButton stopSimButton;
    private StyledButton resetButton;

    // ---- Live Prediction Display ----
    private RouteMapPanel routeMapPanel;
    private JLabel trackCurrentLocVal;
    private JLabel trackNextStopVal;
    private JLabel trackRemainingDistVal;
    private JLabel trackStatusVal;
    private JLabel simBannerLabel;

    private JPanel resultCardBody;
    private CardLayout resultStateLayout;
    private JLabel resHeaderBusLabel;
    private StatusBadge resTrafficBadge;
    private JLabel resHeadlineEta;
    private JLabel resClockEta;
    private JLabel resAutoNote;
    private JLabel resBusNumber;
    private JLabel resDestination;
    private JLabel resRemainingDist;
    private JLabel resAvgSpeed;
    private JLabel resTrafficText;
    private JLabel resFormulaText;
    private TrafficComparisonPanel comparisonPanel;

    private static String chooseFontFamily() {
        String[] preferred = {"Arial", "Tahoma", "Segoe UI", "SansSerif"};
        String[] available = GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames();
        for (String p : preferred) {
            for (String a : available) {
                if (a.equalsIgnoreCase(p)) {
                    return a;
                }
            }
        }
        return Font.SANS_SERIF;
    }

    public BusTrackingGUI(List<Bus> buses) {
        super("Intelligent Bus Arrival Time Prediction System");
        this.buses = new ArrayList<>(buses);
        this.predictor = new ArrivalPredictor();
        this.simulation = new BusSimulation(this);
        this.simulation.setTrafficCondition(selectedTraffic);

        initFrame();
        buildUI();
        populateInitialState();
        startClock();
    }

    private void initFrame() {
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        setSize(1240, 760);
        setMinimumSize(new Dimension(1020, 640));
        setLocationRelativeTo(null);

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                confirmAndExit();
            }
        });
    }

    private void buildUI() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(CANVAS_BG);

        root.add(buildSidebar(), BorderLayout.WEST);

        JPanel rightContainer = new JPanel(new BorderLayout());
        rightContainer.setBackground(CANVAS_BG);
        rightContainer.add(buildHeader(), BorderLayout.NORTH);

        cardLayout = new CardLayout();
        contentCards = new JPanel(cardLayout);
        contentCards.setBackground(CANVAS_BG);

        contentCards.add(buildDashboardPage(), PAGE_DASHBOARD);
        contentCards.add(buildPredictionPage(), PAGE_PREDICTION);
        contentCards.add(buildRoutesPage(), PAGE_ROUTES);
        contentCards.add(buildAboutPage(), PAGE_ABOUT);

        rightContainer.add(contentCards, BorderLayout.CENTER);
        root.add(rightContainer, BorderLayout.CENTER);

        setContentPane(root);
        switchPage(PAGE_DASHBOARD);
    }

    // =========================================================================
    //  SIDEBAR NAVIGATION
    // =========================================================================
    private JPanel buildSidebar() {
        JPanel sidebar = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                GradientPaint gp = new GradientPaint(0, 0, NAVY_DARK, 0, getHeight(), new Color(9, 29, 56));
                g2.setPaint(gp);
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.dispose();
            }
        };
        sidebar.setPreferredSize(new Dimension(246, 0));
        sidebar.setBorder(new EmptyBorder(18, 14, 16, 14));

        // Brand Header
        JPanel brandPanel = new JPanel(new BorderLayout(10, 0));
        brandPanel.setOpaque(false);
        brandPanel.setBorder(new EmptyBorder(2, 2, 18, 2));

        JPanel emblem = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setPaint(new GradientPaint(0, 0, SKY_ACCENT, getWidth(), getHeight(), PRIMARY_BLUE));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                paintBusGlyph(g2, 9, 10, 22, 20, Color.WHITE);
                g2.dispose();
            }
        };
        emblem.setOpaque(false);
        emblem.setPreferredSize(new Dimension(40, 40));

        JPanel brandText = new JPanel();
        brandText.setLayout(new BoxLayout(brandText, BoxLayout.Y_AXIS));
        brandText.setOpaque(false);

        JLabel appShort = new JLabel("TransitPredict");
        appShort.setFont(new Font(FONT_FAMILY, Font.BOLD, 16));
        appShort.setForeground(Color.WHITE);

        JLabel appSub = new JLabel("Bus ETA Dashboard");
        appSub.setFont(new Font(FONT_FAMILY, Font.PLAIN, 11));
        appSub.setForeground(new Color(148, 197, 240));

        brandText.add(appShort);
        brandText.add(Box.createVerticalStrut(1));
        brandText.add(appSub);

        brandPanel.add(emblem, BorderLayout.WEST);
        brandPanel.add(brandText, BorderLayout.CENTER);

        // Navigation Items
        JPanel navList = new JPanel();
        navList.setLayout(new BoxLayout(navList, BoxLayout.Y_AXIS));
        navList.setOpaque(false);

        JLabel navHeading = new JLabel("  NAVIGATION");
        navHeading.setFont(new Font(FONT_FAMILY, Font.BOLD, 10));
        navHeading.setForeground(new Color(125, 165, 205));
        navHeading.setAlignmentX(Component.LEFT_ALIGNMENT);
        navHeading.setBorder(new EmptyBorder(6, 4, 10, 0));
        navList.add(navHeading);

        navDashboard = new NavButton("Dashboard", "dashboard");
        navPrediction = new NavButton("Live Prediction", "predict");
        navRoutes = new NavButton("Routes & Stops", "routes");
        navAbout = new NavButton("About Project", "about");

        navDashboard.addActionListener(e -> switchPage(PAGE_DASHBOARD));
        navPrediction.addActionListener(e -> switchPage(PAGE_PREDICTION));
        navRoutes.addActionListener(e -> switchPage(PAGE_ROUTES));
        navAbout.addActionListener(e -> switchPage(PAGE_ABOUT));

        navList.add(navDashboard);
        navList.add(Box.createVerticalStrut(6));
        navList.add(navPrediction);
        navList.add(Box.createVerticalStrut(6));
        navList.add(navRoutes);
        navList.add(Box.createVerticalStrut(6));
        navList.add(navAbout);

        JPanel topGroup = new JPanel(new BorderLayout());
        topGroup.setOpaque(false);
        topGroup.add(brandPanel, BorderLayout.NORTH);
        topGroup.add(navList, BorderLayout.CENTER);

        // Bottom Demo Note + Exit
        JPanel bottomGroup = new JPanel();
        bottomGroup.setLayout(new BoxLayout(bottomGroup, BoxLayout.Y_AXIS));
        bottomGroup.setOpaque(false);

        RoundedPanel demoBadge = new RoundedPanel(12, new Color(18, 55, 99), new Color(56, 189, 248, 90));
        demoBadge.setLayout(new BoxLayout(demoBadge, BoxLayout.Y_AXIS));
        demoBadge.setBorder(new EmptyBorder(10, 12, 10, 12));
        demoBadge.setMaximumSize(new Dimension(210, 68));
        demoBadge.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel demoTitle = new JLabel("SIMULATED MODE");
        demoTitle.setFont(new Font(FONT_FAMILY, Font.BOLD, 10));
        demoTitle.setForeground(SKY_ACCENT);

        JLabel demoDesc = new JLabel("<html>Software-simulated tracking<br>for demo (not live GPS).</html>");
        demoDesc.setFont(new Font(FONT_FAMILY, Font.PLAIN, 11));
        demoDesc.setForeground(new Color(203, 224, 245));

        demoBadge.add(demoTitle);
        demoBadge.add(Box.createVerticalStrut(3));
        demoBadge.add(demoDesc);

        NavButton exitBtn = new NavButton("Exit Application", "exit");
        exitBtn.setExitStyle(true);
        exitBtn.addActionListener(e -> confirmAndExit());

        bottomGroup.add(demoBadge);
        bottomGroup.add(Box.createVerticalStrut(12));
        bottomGroup.add(exitBtn);

        sidebar.add(topGroup, BorderLayout.NORTH);
        sidebar.add(bottomGroup, BorderLayout.SOUTH);

        return sidebar;
    }

    // =========================================================================
    //  TOP HEADER BAR
    // =========================================================================
    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(Color.WHITE);
        header.setPreferredSize(new Dimension(0, 66));
        header.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, CARD_BORDER),
                new EmptyBorder(10, 24, 10, 24)
        ));

        JPanel titleWrap = new JPanel();
        titleWrap.setLayout(new BoxLayout(titleWrap, BoxLayout.Y_AXIS));
        titleWrap.setOpaque(false);

        headerTitleLabel = new JLabel("Intelligent Bus Arrival Time Prediction System");
        headerTitleLabel.setFont(FONT_TITLE);
        headerTitleLabel.setForeground(NAVY_DARK);

        headerSubtitleLabel = new JLabel("Real-time simulated transit monitoring & traffic-based ETA dashboard");
        headerSubtitleLabel.setFont(FONT_SMALL);
        headerSubtitleLabel.setForeground(TEXT_MUTED);

        titleWrap.add(headerTitleLabel);
        titleWrap.add(Box.createVerticalStrut(2));
        titleWrap.add(headerSubtitleLabel);

        JPanel rightInfo = new JPanel(new FlowLayout(FlowLayout.RIGHT, 14, 4));
        rightInfo.setOpaque(false);

        headerTrackingBadge = new StatusBadge("Simulation Idle", TEXT_SECONDARY, new Color(226, 232, 240));

        clockLabel = new JLabel("--:--:-- --");
        clockLabel.setFont(new Font(FONT_FAMILY, Font.BOLD, 13));
        clockLabel.setForeground(NAVY_MID);

        rightInfo.add(headerTrackingBadge);
        rightInfo.add(clockLabel);

        header.add(titleWrap, BorderLayout.WEST);
        header.add(rightInfo, BorderLayout.EAST);
        return header;
    }

    // =========================================================================
    //  PAGE 1: DASHBOARD
    // =========================================================================
    private JComponent buildDashboardPage() {
        JPanel page = new ScrollablePanel();
        page.setLayout(new BoxLayout(page, BoxLayout.Y_AXIS));
        page.setBackground(CANVAS_BG);
        page.setBorder(new EmptyBorder(18, 22, 22, 22));

        // Hero Welcome Banner
        RoundedPanel hero = new RoundedPanel(16, NAVY_DARK, null);
        hero.setGradient(NAVY_DARK, ROYAL_BLUE);
        hero.setLayout(new BorderLayout(16, 0));
        hero.setBorder(new EmptyBorder(20, 22, 20, 22));
        hero.setAlignmentX(Component.LEFT_ALIGNMENT);
        hero.setMaximumSize(new Dimension(Integer.MAX_VALUE, 138));

        JPanel heroText = new JPanel();
        heroText.setLayout(new BoxLayout(heroText, BoxLayout.Y_AXIS));
        heroText.setOpaque(false);

        JLabel welcomeTag = new JLabel("WELCOME TO TRANSITPREDICT");
        welcomeTag.setFont(new Font(FONT_FAMILY, Font.BOLD, 10));
        welcomeTag.setForeground(SKY_ACCENT);

        JLabel heroTitle = new JLabel("Intelligent Bus Arrival Time Prediction System");
        heroTitle.setFont(FONT_HERO);
        heroTitle.setForeground(Color.WHITE);

        JLabel heroSub = new JLabel("<html>Track simulated buses across Bengaluru routes, adjust traffic, "
                + "and predict accurate ETA in real time.</html>");
        heroSub.setFont(FONT_BODY);
        heroSub.setForeground(new Color(219, 234, 254));

        heroText.add(welcomeTag);
        heroText.add(Box.createVerticalStrut(4));
        heroText.add(heroTitle);
        heroText.add(Box.createVerticalStrut(5));
        heroText.add(heroSub);

        JPanel heroCtaWrap = new JPanel(new GridBagLayout());
        heroCtaWrap.setOpaque(false);
        StyledButton openPredictBtn = new StyledButton("Open Prediction \u2192", Color.WHITE, NAVY_DARK);
        openPredictBtn.setHoverColor(SKY_LIGHT);
        openPredictBtn.setPreferredSize(new Dimension(168, 40));
        openPredictBtn.addActionListener(e -> switchPage(PAGE_PREDICTION));
        heroCtaWrap.add(openPredictBtn);

        hero.add(heroText, BorderLayout.CENTER);
        hero.add(heroCtaWrap, BorderLayout.EAST);

        // KPI Row (4 Cards)
        JPanel kpiRow = new JPanel(new GridLayout(1, 4, 16, 0));
        kpiRow.setOpaque(false);
        kpiRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        kpiRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 122));

        kpiTotalBusesVal = new JLabel(String.valueOf(buses.size()));
        kpiRoutesVal = new JLabel(String.valueOf(countUniqueRoutes()));
        kpiTrackingVal = new JLabel("Idle");
        kpiTrackingSub = new JLabel("Ready to start simulation");
        kpiTrafficVal = new JLabel(selectedTraffic.getShortName());
        kpiTrafficSub = new JLabel("75% of base speed");

        kpiRow.add(createKpiCard("Total Buses Available", kpiTotalBusesVal,
                "Registered demo fleet", PRIMARY_BLUE, LIGHT_BLUE_BG, "bus"));
        kpiRow.add(createKpiCard("Available Routes", kpiRoutesVal,
                countTotalStops() + " total bus stops", ROYAL_BLUE, SKY_LIGHT, "route"));
        kpiRow.add(createKpiCard("Tracking Status", kpiTrackingVal,
                kpiTrackingSub, GREEN, GREEN_BG, "signal"));
        kpiRow.add(createKpiCard("Traffic Mode", kpiTrafficVal,
                kpiTrafficSub, AMBER, AMBER_BG, "traffic"));

        // Fleet Overview Card
        RoundedPanel fleetCard = new RoundedPanel(14, CARD_BG, CARD_BORDER);
        fleetCard.setLayout(new BorderLayout(0, 14));
        fleetCard.setBorder(new EmptyBorder(18, 20, 18, 20));
        fleetCard.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel fleetHeader = new JPanel(new BorderLayout());
        fleetHeader.setOpaque(false);
        JLabel fleetTitle = new JLabel("Active Bus Fleet (Simulated Locations)");
        fleetTitle.setFont(FONT_SECTION);
        fleetTitle.setForeground(NAVY_DARK);
        JLabel fleetHint = new JLabel("Select a bus to track & predict");
        fleetHint.setFont(FONT_SMALL);
        fleetHint.setForeground(TEXT_MUTED);
        fleetHeader.add(fleetTitle, BorderLayout.WEST);
        fleetHeader.add(fleetHint, BorderLayout.EAST);

        JPanel fleetList = new JPanel();
        fleetList.setLayout(new BoxLayout(fleetList, BoxLayout.Y_AXIS));
        fleetList.setOpaque(false);

        fleetRows.clear();
        for (int i = 0; i < buses.size(); i++) {
            Bus b = buses.get(i);
            FleetRowRefs refs = buildFleetRow(b);
            fleetRows.add(refs);
            fleetList.add(refs.panel);
            if (i < buses.size() - 1) {
                fleetList.add(Box.createVerticalStrut(10));
            }
        }

        fleetCard.add(fleetHeader, BorderLayout.NORTH);
        fleetCard.add(fleetList, BorderLayout.CENTER);

        // Quick Demo Guide Strip
        RoundedPanel demoStrip = new RoundedPanel(14, LIGHT_BLUE_BG, LIGHT_BLUE_BORDER);
        demoStrip.setLayout(new GridLayout(1, 4, 14, 0));
        demoStrip.setBorder(new EmptyBorder(14, 18, 14, 18));
        demoStrip.setAlignmentX(Component.LEFT_ALIGNMENT);
        demoStrip.setMaximumSize(new Dimension(Integer.MAX_VALUE, 90));

        demoStrip.add(createStepTip("1", "Select Bus & Stop", "Choose a bus and target destination stop."));
        demoStrip.add(createStepTip("2", "Start Simulation", "Watch live position & distance update."));
        demoStrip.add(createStepTip("3", "Set Traffic Level", "Pick Low, Moderate, or Heavy traffic."));
        demoStrip.add(createStepTip("4", "Predict ETA", "Compare arrival time and clock ETA."));

        page.add(hero);
        page.add(Box.createVerticalStrut(18));
        page.add(kpiRow);
        page.add(Box.createVerticalStrut(18));
        page.add(fleetCard);
        page.add(Box.createVerticalStrut(18));
        page.add(demoStrip);
        page.add(Box.createVerticalGlue());

        return wrapScroll(page);
    }

    private JPanel createKpiCard(String title, JLabel valueLabel, String subText,
                                 Color accent, Color softBg, String iconType) {
        return createKpiCard(title, valueLabel, new JLabel(subText), accent, softBg, iconType);
    }

    private JPanel createKpiCard(String title, JLabel valueLabel, JLabel subLabel,
                                 Color accent, Color softBg, String iconType) {
        RoundedPanel card = new RoundedPanel(14, CARD_BG, CARD_BORDER);
        card.setLayout(new BorderLayout(10, 0));
        card.setBorder(new EmptyBorder(16, 18, 16, 16));

        JPanel left = new JPanel();
        left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));
        left.setOpaque(false);

        JLabel titleLbl = new JLabel(title);
        titleLbl.setFont(FONT_SMALL_BOLD);
        titleLbl.setForeground(TEXT_MUTED);

        valueLabel.setFont(FONT_KPI);
        valueLabel.setForeground(NAVY_DARK);

        subLabel.setFont(FONT_SMALL);
        subLabel.setForeground(TEXT_SECONDARY);

        left.add(titleLbl);
        left.add(Box.createVerticalStrut(6));
        left.add(valueLabel);
        left.add(Box.createVerticalStrut(4));
        left.add(subLabel);

        JPanel iconCircle = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(softBg);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                paintIcon(g2, iconType, 11, 11, 20, accent);
                g2.dispose();
            }
        };
        iconCircle.setOpaque(false);
        iconCircle.setPreferredSize(new Dimension(42, 42));

        JPanel iconWrap = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        iconWrap.setOpaque(false);
        iconWrap.add(iconCircle);

        card.add(left, BorderLayout.CENTER);
        card.add(iconWrap, BorderLayout.EAST);
        return card;
    }

    private FleetRowRefs buildFleetRow(Bus bus) {
        RoundedPanel row = new RoundedPanel(12, new Color(248, 251, 255), CARD_BORDER);
        row.setLayout(new BorderLayout(12, 0));
        row.setBorder(new EmptyBorder(10, 14, 10, 14));
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 72));

        // Left: Bus Icon + Number + Route
        JPanel left = new JPanel(new BorderLayout(10, 0));
        left.setOpaque(false);
        left.setPreferredSize(new Dimension(340, 44));

        JPanel busChip = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(NAVY_DARK);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                paintBusGlyph(g2, 9, 10, 22, 18, Color.WHITE);
                g2.dispose();
            }
        };
        busChip.setOpaque(false);
        busChip.setPreferredSize(new Dimension(40, 38));

        JPanel busChipWrap = new JPanel(new GridBagLayout());
        busChipWrap.setOpaque(false);
        busChipWrap.add(busChip);

        JPanel textCol = new JPanel();
        textCol.setLayout(new BoxLayout(textCol, BoxLayout.Y_AXIS));
        textCol.setOpaque(false);

        JLabel busNum = new JLabel(bus.getBusNumber() + "   \u2022   " + bus.getRoute().getRouteId());
        busNum.setFont(FONT_BODY_BOLD);
        busNum.setForeground(NAVY_DARK);

        JLabel routeLine = new JLabel(bus.getRoute().getRouteName()
                + "  (" + String.format("%.1f km", bus.getRoute().getTotalDistanceKm())
                + " | " + bus.getRoute().getStopCount() + " stops)");
        routeLine.setFont(FONT_SMALL);
        routeLine.setForeground(TEXT_SECONDARY);

        textCol.add(Box.createVerticalGlue());
        textCol.add(busNum);
        textCol.add(Box.createVerticalStrut(3));
        textCol.add(routeLine);
        textCol.add(Box.createVerticalGlue());

        left.add(busChipWrap, BorderLayout.WEST);
        left.add(textCol, BorderLayout.CENTER);

        // Center: Location + mini progress bar
        JPanel center = new JPanel();
        center.setLayout(new BoxLayout(center, BoxLayout.Y_AXIS));
        center.setOpaque(false);
        center.setPreferredSize(new Dimension(190, 40));

        JLabel locLabel = new JLabel(bus.getCurrentLocationLabel());
        locLabel.setFont(new Font(FONT_FAMILY, Font.BOLD, 11));
        locLabel.setForeground(ROYAL_BLUE);

        JProgressBar progress = new JProgressBar(0, 100);
        progress.setValue((int) Math.round(bus.getProgressPercent()));
        progress.setPreferredSize(new Dimension(180, 7));
        progress.setMaximumSize(new Dimension(220, 7));
        progress.setForeground(PRIMARY_BLUE);
        progress.setBackground(new Color(219, 234, 254));
        progress.setBorderPainted(false);

        center.add(Box.createVerticalStrut(5));
        center.add(locLabel);
        center.add(Box.createVerticalStrut(6));
        center.add(progress);

        // Right: Status badge + Quick track button
        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 5));
        right.setOpaque(false);

        StatusBadge statusBadge = new StatusBadge(bus.getStatus(), ROYAL_BLUE, SKY_LIGHT);

        StyledButton trackBtn = new StyledButton("Track & Predict", PRIMARY_BLUE, Color.WHITE);
        trackBtn.setHoverColor(NAVY_MID);
        trackBtn.setFont(FONT_SMALL_BOLD);
        trackBtn.setPreferredSize(new Dimension(118, 30));
        trackBtn.addActionListener(e -> {
            selectBusAndOpenPredictor(bus);
        });

        right.add(statusBadge);
        right.add(trackBtn);

        row.add(left, BorderLayout.WEST);
        row.add(center, BorderLayout.CENTER);
        row.add(right, BorderLayout.EAST);

        return new FleetRowRefs(bus, row, locLabel, progress, statusBadge);
    }

    private JPanel createStepTip(String stepNo, String title, String desc) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        p.setOpaque(false);

        JPanel badge = new JPanel(new GridBagLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(NAVY_DARK);
                g2.fillOval(0, 0, getWidth(), getHeight());
                g2.dispose();
            }
        };
        badge.setOpaque(false);
        badge.setPreferredSize(new Dimension(28, 28));
        JLabel num = new JLabel(stepNo);
        num.setFont(FONT_SMALL_BOLD);
        num.setForeground(Color.WHITE);
        badge.add(num);

        JPanel text = new JPanel();
        text.setLayout(new BoxLayout(text, BoxLayout.Y_AXIS));
        text.setOpaque(false);
        JLabel t = new JLabel(title);
        t.setFont(FONT_SMALL_BOLD);
        t.setForeground(NAVY_DARK);
        JLabel d = new JLabel("<html>" + desc + "</html>");
        d.setFont(FONT_SMALL);
        d.setForeground(TEXT_SECONDARY);
        text.add(t);
        text.add(Box.createVerticalStrut(2));
        text.add(d);

        p.setLayout(new BorderLayout(8, 0));
        p.add(badge, BorderLayout.WEST);
        p.add(text, BorderLayout.CENTER);
        return p;
    }

    // =========================================================================
    //  PAGE 2: LIVE PREDICTION (Core Demo Screen)
    // =========================================================================
    private JComponent buildPredictionPage() {
        JPanel page = new ScrollablePanel();
        page.setLayout(new BorderLayout(0, 12));
        page.setBackground(CANVAS_BG);
        page.setBorder(new EmptyBorder(14, 18, 16, 18));

        // Top Disclaimer Banner
        RoundedPanel banner = new RoundedPanel(10, LIGHT_BLUE_BG, LIGHT_BLUE_BORDER);
        banner.setLayout(new BorderLayout(10, 0));
        banner.setBorder(new EmptyBorder(8, 12, 8, 12));

        JPanel bannerLeft = new JPanel(new BorderLayout(8, 0));
        bannerLeft.setOpaque(false);
        JPanel infoDot = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                paintIcon(g2, "about", 0, 1, 15, ROYAL_BLUE);
                g2.dispose();
            }
        };
        infoDot.setOpaque(false);
        infoDot.setPreferredSize(new Dimension(16, 16));

        JLabel bannerText = new JLabel("<html><b>Simulated Tracking Mode:</b> Movement &amp; distances are "
                + "software-simulated for demo (not live GPS hardware).</html>");
        bannerText.setFont(FONT_SMALL);
        bannerText.setForeground(NAVY_MID);

        bannerLeft.add(infoDot, BorderLayout.WEST);
        bannerLeft.add(bannerText, BorderLayout.CENTER);

        simBannerLabel = new JLabel("Status: Ready");
        simBannerLabel.setFont(FONT_SMALL_BOLD);
        simBannerLabel.setForeground(ROYAL_BLUE);

        banner.add(bannerLeft, BorderLayout.CENTER);
        banner.add(simBannerLabel, BorderLayout.EAST);

        // Main Split Area
        JPanel mainGrid = new JPanel(new BorderLayout(14, 0));
        mainGrid.setOpaque(false);

        JPanel controlCol = buildControlPanel();
        controlCol.setPreferredSize(new Dimension(296, 0));

        JPanel rightCol = new JPanel();
        rightCol.setLayout(new BoxLayout(rightCol, BoxLayout.Y_AXIS));
        rightCol.setOpaque(false);

        JPanel mapCard = buildRouteMapCard();
        JPanel resultCard = buildPredictionResultCard();

        rightCol.add(mapCard);
        rightCol.add(Box.createVerticalStrut(14));
        rightCol.add(resultCard);

        mainGrid.add(controlCol, BorderLayout.WEST);
        mainGrid.add(rightCol, BorderLayout.CENTER);

        page.add(banner, BorderLayout.NORTH);
        page.add(mainGrid, BorderLayout.CENTER);

        return wrapScroll(page);
    }

    private JPanel buildControlPanel() {
        RoundedPanel card = new RoundedPanel(14, CARD_BG, CARD_BORDER);
        card.setLayout(new BorderLayout());
        card.setBorder(new EmptyBorder(16, 18, 16, 18));

        JPanel form = new JPanel();
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setOpaque(false);

        // Heading
        JLabel title = new JLabel("Trip & Traffic Controls");
        title.setFont(FONT_SECTION);
        title.setForeground(NAVY_DARK);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel sub = new JLabel("Configure bus, stop, and traffic conditions");
        sub.setFont(FONT_SMALL);
        sub.setForeground(TEXT_MUTED);
        sub.setAlignmentX(Component.LEFT_ALIGNMENT);

        form.add(title);
        form.add(Box.createVerticalStrut(2));
        form.add(sub);
        form.add(Box.createVerticalStrut(14));

        // 1. Bus Selection
        form.add(createFieldLabel("1. Select Bus"));
        form.add(Box.createVerticalStrut(5));
        busComboBox = new JComboBox<>(buses.toArray(new Bus[0]));
        styleComboBox(busComboBox);
        busComboBox.addActionListener(e -> {
            if (!updatingCombos) {
                handleBusSelectionChanged();
            }
        });
        form.add(busComboBox);
        form.add(Box.createVerticalStrut(8));

        // Mini selected bus info card
        RoundedPanel busMeta = new RoundedPanel(10, LIGHT_BLUE_BG, LIGHT_BLUE_BORDER);
        busMeta.setLayout(new BoxLayout(busMeta, BoxLayout.Y_AXIS));
        busMeta.setBorder(new EmptyBorder(9, 11, 9, 11));
        busMeta.setAlignmentX(Component.LEFT_ALIGNMENT);
        busMeta.setMaximumSize(new Dimension(Integer.MAX_VALUE, 68));

        busMetaRouteLabel = new JLabel("Route: -");
        busMetaRouteLabel.setFont(FONT_SMALL_BOLD);
        busMetaRouteLabel.setForeground(NAVY_DARK);

        busMetaDriverLabel = new JLabel("Driver: -  |  Capacity: -");
        busMetaDriverLabel.setFont(FONT_SMALL);
        busMetaDriverLabel.setForeground(TEXT_SECONDARY);

        busMetaStopsLabel = new JLabel("Total Distance: -");
        busMetaStopsLabel.setFont(FONT_SMALL);
        busMetaStopsLabel.setForeground(ROYAL_BLUE);

        busMeta.add(busMetaRouteLabel);
        busMeta.add(Box.createVerticalStrut(2));
        busMeta.add(busMetaDriverLabel);
        busMeta.add(Box.createVerticalStrut(2));
        busMeta.add(busMetaStopsLabel);

        form.add(busMeta);
        form.add(Box.createVerticalStrut(12));

        // 2. Destination Stop
        form.add(createFieldLabel("2. Select Destination Bus Stop"));
        form.add(Box.createVerticalStrut(5));
        destinationComboBox = new JComboBox<>();
        styleComboBox(destinationComboBox);
        destinationComboBox.addActionListener(e -> {
            if (!updatingCombos) {
                handleDestinationChanged();
            }
        });
        form.add(destinationComboBox);
        form.add(Box.createVerticalStrut(12));

        // 3. Base Speed
        JPanel speedLabelRow = new JPanel(new BorderLayout());
        speedLabelRow.setOpaque(false);
        speedLabelRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        speedLabelRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 18));
        JLabel speedLbl = new JLabel("3. Base Bus Speed (km/h)");
        speedLbl.setFont(FONT_SMALL_BOLD);
        speedLbl.setForeground(NAVY_MID);
        effectiveSpeedPreviewLabel = new JLabel("Eff: 30.0 km/h");
        effectiveSpeedPreviewLabel.setFont(FONT_SMALL_BOLD);
        effectiveSpeedPreviewLabel.setForeground(ROYAL_BLUE);
        speedLabelRow.add(speedLbl, BorderLayout.WEST);
        speedLabelRow.add(effectiveSpeedPreviewLabel, BorderLayout.EAST);

        form.add(speedLabelRow);
        form.add(Box.createVerticalStrut(5));

        baseSpeedField = new JTextField("40");
        baseSpeedField.setFont(FONT_BODY_BOLD);
        baseSpeedField.setForeground(TEXT_PRIMARY);
        baseSpeedField.setBackground(Color.WHITE);
        baseSpeedField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(CARD_BORDER, 1, true),
                new EmptyBorder(6, 10, 6, 10)
        ));
        baseSpeedField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        baseSpeedField.setAlignmentX(Component.LEFT_ALIGNMENT);
        baseSpeedField.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            private void changed() {
                updateEffectiveSpeedPreview();
            }
            @Override public void insertUpdate(javax.swing.event.DocumentEvent e) { changed(); }
            @Override public void removeUpdate(javax.swing.event.DocumentEvent e) { changed(); }
            @Override public void changedUpdate(javax.swing.event.DocumentEvent e) { changed(); }
        });
        form.add(baseSpeedField);
        form.add(Box.createVerticalStrut(12));

        // 4. Traffic Condition Cards
        form.add(createFieldLabel("4. Traffic Condition"));
        form.add(Box.createVerticalStrut(6));

        JPanel trafficGrid = new JPanel(new GridLayout(1, 3, 7, 0));
        trafficGrid.setOpaque(false);
        trafficGrid.setAlignmentX(Component.LEFT_ALIGNMENT);
        trafficGrid.setPreferredSize(new Dimension(256, 62));
        trafficGrid.setMinimumSize(new Dimension(200, 62));
        trafficGrid.setMaximumSize(new Dimension(Integer.MAX_VALUE, 62));

        trafficLowBtn = new TrafficOptionButton(ArrivalPredictor.TrafficCondition.LOW, GREEN, GREEN_BG);
        trafficModBtn = new TrafficOptionButton(ArrivalPredictor.TrafficCondition.MODERATE, AMBER, AMBER_BG);
        trafficHeavyBtn = new TrafficOptionButton(ArrivalPredictor.TrafficCondition.HEAVY, RED, RED_BG);

        trafficLowBtn.addActionListener(e -> setTrafficCondition(ArrivalPredictor.TrafficCondition.LOW));
        trafficModBtn.addActionListener(e -> setTrafficCondition(ArrivalPredictor.TrafficCondition.MODERATE));
        trafficHeavyBtn.addActionListener(e -> setTrafficCondition(ArrivalPredictor.TrafficCondition.HEAVY));

        trafficGrid.add(trafficLowBtn);
        trafficGrid.add(trafficModBtn);
        trafficGrid.add(trafficHeavyBtn);
        form.add(trafficGrid);
        form.add(Box.createVerticalStrut(16));

        // Predict Button
        predictButton = new StyledButton("Predict Arrival Time", PRIMARY_BLUE, Color.WHITE);
        predictButton.setHoverColor(NAVY_MID);
        predictButton.setFont(new Font(FONT_FAMILY, Font.BOLD, 14));
        predictButton.setAlignmentX(Component.LEFT_ALIGNMENT);
        predictButton.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        predictButton.setPreferredSize(new Dimension(280, 44));
        predictButton.addActionListener(e -> handlePredictEta());
        form.add(predictButton);
        form.add(Box.createVerticalStrut(10));

        // Simulation Buttons Row
        JPanel simRow = new JPanel(new GridLayout(1, 2, 8, 0));
        simRow.setOpaque(false);
        simRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        simRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));

        startSimButton = new StyledButton("Start Simulation", GREEN, Color.WHITE);
        startSimButton.setHoverColor(new Color(22, 101, 52));
        startSimButton.setFont(FONT_SMALL_BOLD);
        startSimButton.addActionListener(e -> handleStartSimulation());

        stopSimButton = new StyledButton("Stop Simulation", RED, Color.WHITE);
        stopSimButton.setHoverColor(new Color(153, 27, 27));
        stopSimButton.setFont(FONT_SMALL_BOLD);
        stopSimButton.setEnabled(false);
        stopSimButton.addActionListener(e -> handleStopSimulation());

        simRow.add(startSimButton);
        simRow.add(stopSimButton);
        form.add(simRow);
        form.add(Box.createVerticalStrut(8));

        // Reset Button
        resetButton = new StyledButton("Reset Trip & Inputs", new Color(241, 245, 249), NAVY_DARK);
        resetButton.setBorderColor(CARD_BORDER);
        resetButton.setHoverColor(new Color(226, 232, 240));
        resetButton.setFont(FONT_SMALL_BOLD);
        resetButton.setAlignmentX(Component.LEFT_ALIGNMENT);
        resetButton.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        resetButton.addActionListener(e -> handleReset());
        form.add(resetButton);

        card.add(form, BorderLayout.NORTH);
        return card;
    }

    private JPanel buildRouteMapCard() {
        RoundedPanel card = new RoundedPanel(14, CARD_BG, CARD_BORDER);
        card.setLayout(new BorderLayout(0, 10));
        card.setBorder(new EmptyBorder(13, 16, 13, 16));
        card.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 232));

        JPanel head = new JPanel(new BorderLayout());
        head.setOpaque(false);
        JLabel title = new JLabel("Live Simulated Route Progress");
        title.setFont(FONT_SECTION);
        title.setForeground(NAVY_DARK);
        JLabel sub = new JLabel("Simulated stop-to-stop movement");
        sub.setFont(FONT_SMALL);
        sub.setForeground(TEXT_MUTED);
        head.add(title, BorderLayout.WEST);
        head.add(sub, BorderLayout.EAST);

        routeMapPanel = new RouteMapPanel();
        routeMapPanel.setPreferredSize(new Dimension(560, 126));

        // 4 Live Tracking Stat Chips
        JPanel statsRow = new JPanel(new GridLayout(1, 4, 10, 0));
        statsRow.setOpaque(false);

        trackCurrentLocVal = new JLabel("-");
        trackNextStopVal = new JLabel("-");
        trackRemainingDistVal = new JLabel("-");
        trackStatusVal = new JLabel("-");

        statsRow.add(createMiniStat("LOCATION", trackCurrentLocVal, NAVY_DARK));
        statsRow.add(createMiniStat("NEXT STOP", trackNextStopVal, ROYAL_BLUE));
        statsRow.add(createMiniStat("REMAINING", trackRemainingDistVal, PRIMARY_BLUE));
        statsRow.add(createMiniStat("STATUS", trackStatusVal, GREEN));

        card.add(head, BorderLayout.NORTH);
        card.add(routeMapPanel, BorderLayout.CENTER);
        card.add(statsRow, BorderLayout.SOUTH);

        return card;
    }

    private JPanel createMiniStat(String label, JLabel valueLabel, Color accent) {
        RoundedPanel chip = new RoundedPanel(10, new Color(248, 251, 255), CARD_BORDER);
        chip.setLayout(new BorderLayout(0, 3));
        chip.setBorder(new EmptyBorder(8, 10, 8, 10));

        JLabel k = new JLabel(label);
        k.setFont(new Font(FONT_FAMILY, Font.BOLD, 9));
        k.setForeground(TEXT_MUTED);

        valueLabel.setFont(new Font(FONT_FAMILY, Font.BOLD, 12));
        valueLabel.setForeground(accent);

        chip.add(k, BorderLayout.NORTH);
        chip.add(valueLabel, BorderLayout.CENTER);
        return chip;
    }

    private JPanel buildPredictionResultCard() {
        RoundedPanel outer = new RoundedPanel(14, CARD_BG, CARD_BORDER);
        outer.setLayout(new BorderLayout());
        outer.setAlignmentX(Component.LEFT_ALIGNMENT);

        resultStateLayout = new CardLayout();
        resultCardBody = new JPanel(resultStateLayout);
        resultCardBody.setOpaque(false);

        // ---- Empty / Prompt State ----
        JPanel emptyState = new JPanel(new GridBagLayout());
        emptyState.setOpaque(false);
        emptyState.setBorder(new EmptyBorder(36, 24, 36, 24));

        JPanel emptyInner = new JPanel();
        emptyInner.setLayout(new BoxLayout(emptyInner, BoxLayout.Y_AXIS));
        emptyInner.setOpaque(false);

        JPanel clockCircle = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(LIGHT_BLUE_BG);
                g2.fillOval(0, 0, getWidth(), getHeight());
                paintIcon(g2, "clock", 14, 14, 24, ROYAL_BLUE);
                g2.dispose();
            }
        };
        clockCircle.setOpaque(false);
        clockCircle.setPreferredSize(new Dimension(52, 52));
        clockCircle.setMaximumSize(new Dimension(52, 52));
        clockCircle.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel eTitle = new JLabel("Ready to Predict Arrival Time");
        eTitle.setFont(FONT_SECTION);
        eTitle.setForeground(NAVY_DARK);
        eTitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel eDesc = new JLabel("<html><center>Select a bus, destination stop, and traffic condition,<br>"
                + "then click <b>Predict Arrival Time</b> to view the calculated ETA.</center></html>");
        eDesc.setFont(FONT_BODY);
        eDesc.setForeground(TEXT_MUTED);
        eDesc.setAlignmentX(Component.CENTER_ALIGNMENT);

        emptyInner.add(clockCircle);
        emptyInner.add(Box.createVerticalStrut(10));
        emptyInner.add(eTitle);
        emptyInner.add(Box.createVerticalStrut(5));
        emptyInner.add(eDesc);
        emptyState.add(emptyInner);

        // ---- Populated Result State ----
        JPanel populated = new JPanel(new BorderLayout());
        populated.setOpaque(false);

        // Navy Result Header Strip
        RoundedPanel headerBar = new RoundedPanel(12, NAVY_DARK, null);
        headerBar.setTopRoundedOnly(true);
        headerBar.setGradient(NAVY_DARK, NAVY_MID);
        headerBar.setLayout(new BorderLayout());
        headerBar.setBorder(new EmptyBorder(12, 20, 12, 20));

        resHeaderBusLabel = new JLabel("ETA PREDICTION RESULT");
        resHeaderBusLabel.setFont(new Font(FONT_FAMILY, Font.BOLD, 13));
        resHeaderBusLabel.setForeground(Color.WHITE);

        resTrafficBadge = new StatusBadge("Moderate Traffic", AMBER, AMBER_BG);

        headerBar.add(resHeaderBusLabel, BorderLayout.WEST);
        headerBar.add(resTrafficBadge, BorderLayout.EAST);

        // Body
        JPanel popBody = new JPanel();
        popBody.setLayout(new BoxLayout(popBody, BoxLayout.Y_AXIS));
        popBody.setOpaque(false);
        popBody.setBorder(new EmptyBorder(12, 16, 12, 16));

        // Hero ETA Readout Row
        RoundedPanel etaHero = new RoundedPanel(12, LIGHT_BLUE_BG, LIGHT_BLUE_BORDER);
        etaHero.setLayout(new BorderLayout(12, 0));
        etaHero.setBorder(new EmptyBorder(10, 16, 12, 16));
        etaHero.setAlignmentX(Component.LEFT_ALIGNMENT);
        etaHero.setMaximumSize(new Dimension(Integer.MAX_VALUE, 88));
        etaHero.setPreferredSize(new Dimension(540, 82));

        JPanel etaLeft = new JPanel();
        etaLeft.setLayout(new BoxLayout(etaLeft, BoxLayout.Y_AXIS));
        etaLeft.setOpaque(false);
        JLabel etaTag = new JLabel("PREDICTED ARRIVAL IN");
        etaTag.setFont(new Font(FONT_FAMILY, Font.BOLD, 10));
        etaTag.setForeground(ROYAL_BLUE);
        resHeadlineEta = new JLabel("10 Minutes");
        resHeadlineEta.setFont(FONT_ETA);
        resHeadlineEta.setForeground(NAVY_DARK);
        resHeadlineEta.setBorder(new EmptyBorder(0, 0, 0, 12));
        etaLeft.add(etaTag);
        etaLeft.add(Box.createVerticalStrut(2));
        etaLeft.add(resHeadlineEta);

        JPanel etaRight = new JPanel();
        etaRight.setLayout(new BoxLayout(etaRight, BoxLayout.Y_AXIS));
        etaRight.setOpaque(false);
        JLabel clkTag = new JLabel("ESTIMATED ARRIVAL TIME");
        clkTag.setFont(new Font(FONT_FAMILY, Font.BOLD, 10));
        clkTag.setForeground(TEXT_MUTED);
        clkTag.setAlignmentX(Component.RIGHT_ALIGNMENT);
        resClockEta = new JLabel("--:-- --");
        resClockEta.setFont(new Font(FONT_FAMILY, Font.BOLD, 21));
        resClockEta.setForeground(PRIMARY_BLUE);
        resClockEta.setAlignmentX(Component.RIGHT_ALIGNMENT);
        resAutoNote = new JLabel("Calculated using live simulation");
        resAutoNote.setFont(FONT_SMALL);
        resAutoNote.setForeground(TEXT_SECONDARY);
        resAutoNote.setAlignmentX(Component.RIGHT_ALIGNMENT);
        etaRight.add(clkTag);
        etaRight.add(Box.createVerticalStrut(1));
        etaRight.add(resClockEta);
        etaRight.add(Box.createVerticalStrut(1));
        etaRight.add(resAutoNote);

        etaHero.add(etaLeft, BorderLayout.WEST);
        etaHero.add(etaRight, BorderLayout.EAST);

        // 2x3 Detail Grid
        JPanel detailsGrid = new JPanel(new GridLayout(2, 3, 8, 8));
        detailsGrid.setOpaque(false);
        detailsGrid.setAlignmentX(Component.LEFT_ALIGNMENT);
        detailsGrid.setMaximumSize(new Dimension(Integer.MAX_VALUE, 106));

        resBusNumber = new JLabel("-");
        resDestination = new JLabel("-");
        resRemainingDist = new JLabel("-");
        resAvgSpeed = new JLabel("-");
        resTrafficText = new JLabel("-");
        resFormulaText = new JLabel("-");

        detailsGrid.add(createResultCell("Bus Number", resBusNumber));
        detailsGrid.add(createResultCell("Destination Stop", resDestination));
        detailsGrid.add(createResultCell("Remaining Distance", resRemainingDist));
        detailsGrid.add(createResultCell("Average Speed", resAvgSpeed));
        detailsGrid.add(createResultCell("Traffic Condition", resTrafficText));
        detailsGrid.add(createResultCell("Formula Calculation", resFormulaText));
        resFormulaText.setFont(new Font(FONT_FAMILY, Font.BOLD, 10));

        // Traffic Comparison Chart
        comparisonPanel = new TrafficComparisonPanel();
        comparisonPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        comparisonPanel.setPreferredSize(new Dimension(540, 82));
        comparisonPanel.setMinimumSize(new Dimension(320, 82));
        comparisonPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 84));

        popBody.add(etaHero);
        popBody.add(Box.createVerticalStrut(10));
        popBody.add(detailsGrid);
        popBody.add(Box.createVerticalStrut(10));
        popBody.add(comparisonPanel);

        populated.add(headerBar, BorderLayout.NORTH);
        populated.add(popBody, BorderLayout.CENTER);

        resultCardBody.add(emptyState, "EMPTY");
        resultCardBody.add(populated, "RESULT");
        resultStateLayout.show(resultCardBody, "EMPTY");

        outer.add(resultCardBody, BorderLayout.CENTER);
        return outer;
    }

    private JPanel createResultCell(String label, JLabel valueLabel) {
        RoundedPanel cell = new RoundedPanel(10, new Color(248, 250, 252), CARD_BORDER);
        cell.setLayout(new BoxLayout(cell, BoxLayout.Y_AXIS));
        cell.setBorder(new EmptyBorder(8, 12, 8, 12));

        JLabel l = new JLabel(label);
        l.setFont(FONT_SMALL);
        l.setForeground(TEXT_MUTED);

        valueLabel.setFont(FONT_BODY_BOLD);
        valueLabel.setForeground(NAVY_DARK);

        cell.add(l);
        cell.add(Box.createVerticalStrut(3));
        cell.add(valueLabel);
        return cell;
    }

    // =========================================================================
    //  PAGE 3: ROUTES & STOPS
    // =========================================================================
    private JComponent buildRoutesPage() {
        JPanel page = new ScrollablePanel();
        page.setLayout(new BoxLayout(page, BoxLayout.Y_AXIS));
        page.setBackground(CANVAS_BG);
        page.setBorder(new EmptyBorder(18, 22, 22, 22));

        JLabel intro = new JLabel("Configured Bus Routes & Intermediate Stops");
        intro.setFont(FONT_SECTION);
        intro.setForeground(NAVY_DARK);
        intro.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel introSub = new JLabel("Cumulative distances are measured from each route's starting stop.");
        introSub.setFont(FONT_BODY);
        introSub.setForeground(TEXT_MUTED);
        introSub.setAlignmentX(Component.LEFT_ALIGNMENT);

        page.add(intro);
        page.add(Box.createVerticalStrut(3));
        page.add(introSub);
        page.add(Box.createVerticalStrut(16));

        for (Bus bus : buses) {
            BusRoute route = bus.getRoute();
            RoundedPanel card = new RoundedPanel(14, CARD_BG, CARD_BORDER);
            card.setLayout(new BorderLayout(0, 12));
            card.setBorder(new EmptyBorder(18, 20, 18, 20));
            card.setAlignmentX(Component.LEFT_ALIGNMENT);
            card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 290));

            JPanel head = new JPanel(new BorderLayout());
            head.setOpaque(false);

            JPanel hLeft = new JPanel();
            hLeft.setLayout(new BoxLayout(hLeft, BoxLayout.Y_AXIS));
            hLeft.setOpaque(false);

            JLabel rTitle = new JLabel(route.getRouteId() + "  —  " + route.getRouteName());
            rTitle.setFont(new Font(FONT_FAMILY, Font.BOLD, 16));
            rTitle.setForeground(NAVY_DARK);

            JLabel rMeta = new JLabel("Assigned Bus: " + bus.getBusNumber()
                    + "   \u2022   " + bus.getServiceType()
                    + "   \u2022   Total Distance: " + String.format("%.1f km", route.getTotalDistanceKm())
                    + "   \u2022   Default Speed: " + String.format("%.0f km/h", bus.getDefaultBaseSpeedKmH()));
            rMeta.setFont(FONT_SMALL);
            rMeta.setForeground(TEXT_SECONDARY);

            hLeft.add(rTitle);
            hLeft.add(Box.createVerticalStrut(3));
            hLeft.add(rMeta);

            StyledButton loadBtn = new StyledButton("Load in Predictor  \u2192", PRIMARY_BLUE, Color.WHITE);
            loadBtn.setHoverColor(NAVY_MID);
            loadBtn.setFont(FONT_SMALL_BOLD);
            loadBtn.setPreferredSize(new Dimension(150, 34));
            loadBtn.addActionListener(e -> selectBusAndOpenPredictor(bus));

            head.add(hLeft, BorderLayout.WEST);
            head.add(loadBtn, BorderLayout.EAST);

            // Stops grid
            JPanel stopsPanel = new JPanel(new GridLayout(1, route.getStopCount(), 10, 0));
            stopsPanel.setOpaque(false);

            for (int i = 0; i < route.getStopCount(); i++) {
                BusStop stop = route.getStop(i);
                boolean isStart = (i == 0);
                boolean isEnd = (i == route.getStopCount() - 1);
                Color bg = isEnd ? new Color(220, 252, 231) : (isStart ? LIGHT_BLUE_BG : new Color(248, 250, 252));
                Color border = isEnd ? new Color(134, 239, 172) : (isStart ? LIGHT_BLUE_BORDER : CARD_BORDER);

                RoundedPanel sCard = new RoundedPanel(10, bg, border);
                sCard.setLayout(new BoxLayout(sCard, BoxLayout.Y_AXIS));
                sCard.setBorder(new EmptyBorder(10, 12, 10, 12));

                JLabel stepTag = new JLabel(isStart ? "ORIGIN" : (isEnd ? "TERMINUS" : "STOP " + (i + 1)));
                stepTag.setFont(new Font(FONT_FAMILY, Font.BOLD, 9));
                stepTag.setForeground(isEnd ? GREEN : (isStart ? PRIMARY_BLUE : TEXT_MUTED));
                stepTag.setBorder(new EmptyBorder(0, 0, 0, 8));
                stepTag.setAlignmentX(Component.LEFT_ALIGNMENT);

                JTextArea sName = new JTextArea(stop.getName());
                sName.setFont(FONT_BODY_BOLD);
                sName.setForeground(NAVY_DARK);
                sName.setRows(2);
                sName.setLineWrap(true);
                sName.setWrapStyleWord(true);
                sName.setEditable(false);
                sName.setOpaque(false);
                sName.setBorder(null);
                sName.setAlignmentX(Component.LEFT_ALIGNMENT);

                JLabel sDist = new JLabel(String.format("%.1f km", stop.getDistanceFromStartKm()));
                sDist.setFont(FONT_SMALL_BOLD);
                sDist.setForeground(ROYAL_BLUE);
                sDist.setBorder(new EmptyBorder(0, 0, 0, 8));
                sDist.setAlignmentX(Component.LEFT_ALIGNMENT);

                JTextArea sLand = new JTextArea(stop.getLandmark());
                sLand.setFont(FONT_SMALL);
                sLand.setForeground(TEXT_SECONDARY);
                sLand.setRows(2);
                sLand.setLineWrap(true);
                sLand.setWrapStyleWord(true);
                sLand.setEditable(false);
                sLand.setOpaque(false);
                sLand.setBorder(null);
                sLand.setAlignmentX(Component.LEFT_ALIGNMENT);

                sCard.add(stepTag);
                sCard.add(Box.createVerticalStrut(4));
                sCard.add(sName);
                sCard.add(Box.createVerticalStrut(3));
                sCard.add(sDist);
                sCard.add(Box.createVerticalStrut(4));
                sCard.add(sLand);

                stopsPanel.add(sCard);
            }

            JLabel pathText = new JLabel("Path: " + route.getFormattedPath());
            pathText.setFont(FONT_SMALL_BOLD);
            pathText.setForeground(NAVY_MID);

            card.add(head, BorderLayout.NORTH);
            card.add(stopsPanel, BorderLayout.CENTER);
            card.add(pathText, BorderLayout.SOUTH);

            page.add(card);
            page.add(Box.createVerticalStrut(16));
        }

        page.add(Box.createVerticalGlue());
        return wrapScroll(page);
    }

    // =========================================================================
    //  PAGE 4: ABOUT PROJECT
    // =========================================================================
    private JComponent buildAboutPage() {
        JPanel page = new ScrollablePanel();
        page.setLayout(new BoxLayout(page, BoxLayout.Y_AXIS));
        page.setBackground(CANVAS_BG);
        page.setBorder(new EmptyBorder(18, 22, 22, 22));

        // Purpose card
        RoundedPanel purpose = new RoundedPanel(14, CARD_BG, CARD_BORDER);
        purpose.setLayout(new BoxLayout(purpose, BoxLayout.Y_AXIS));
        purpose.setBorder(new EmptyBorder(16, 20, 16, 20));
        purpose.setAlignmentX(Component.LEFT_ALIGNMENT);
        purpose.setMaximumSize(new Dimension(Integer.MAX_VALUE, 200));

        JLabel pTitle = new JLabel("About Intelligent Bus Arrival Time Prediction System");
        pTitle.setFont(new Font(FONT_FAMILY, Font.BOLD, 16));
        pTitle.setForeground(NAVY_DARK);
        pTitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        JTextArea pBody = new JTextArea(
                "Waiting at a bus stop without knowing when the next bus will arrive wastes time "
                + "and reduces public transport reliability. This engineering college mini-project demonstrates "
                + "a clean, local Java Swing desktop application that predicts bus arrival times by combining "
                + "remaining route distance, simulated real-time movement, and traffic-adjusted average speed. "
                + "No external APIs, internet connection, or paid services are required.");
        pBody.setFont(FONT_BODY);
        pBody.setForeground(TEXT_SECONDARY);
        pBody.setRows(3);
        pBody.setLineWrap(true);
        pBody.setWrapStyleWord(true);
        pBody.setEditable(false);
        pBody.setOpaque(false);
        pBody.setBorder(null);
        pBody.setAlignmentX(Component.LEFT_ALIGNMENT);

        JTextArea disclaimer = new JTextArea(
                "Important Note: Because physical GPS hardware is unavailable in a lab demo, bus movement "
                + "is software-simulated using a Java Swing Timer along predefined Bengaluru routes.");
        disclaimer.setFont(FONT_SMALL_BOLD);
        disclaimer.setForeground(ROYAL_BLUE);
        disclaimer.setRows(2);
        disclaimer.setLineWrap(true);
        disclaimer.setWrapStyleWord(true);
        disclaimer.setEditable(false);
        disclaimer.setOpaque(false);
        disclaimer.setBorder(null);
        disclaimer.setAlignmentX(Component.LEFT_ALIGNMENT);

        purpose.add(pTitle);
        purpose.add(Box.createVerticalStrut(8));
        purpose.add(pBody);
        purpose.add(Box.createVerticalStrut(6));
        purpose.add(disclaimer);

        // Two column row: Formula & Traffic Model + Technology Stack
        JPanel midRow = new JPanel(new GridLayout(1, 2, 16, 0));
        midRow.setOpaque(false);
        midRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        midRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 200));

        RoundedPanel formulaCard = new RoundedPanel(14, LIGHT_BLUE_BG, LIGHT_BLUE_BORDER);
        formulaCard.setLayout(new BoxLayout(formulaCard, BoxLayout.Y_AXIS));
        formulaCard.setBorder(new EmptyBorder(16, 20, 16, 20));

        JLabel fTitle = new JLabel("ETA Prediction Formula");
        fTitle.setFont(FONT_SECTION);
        fTitle.setForeground(NAVY_DARK);
        JLabel fEq = new JLabel("ETA (minutes) = (Distance \u00F7 Speed) \u00D7 60");
        fEq.setFont(new Font(FONT_FAMILY, Font.BOLD, 16));
        fEq.setForeground(PRIMARY_BLUE);
        JLabel fTable = new JLabel("<html><table cellpadding='4' style='font-size:11px; color:#334155;'>"
                + "<tr><td><b>\u25CF Low Traffic</b></td><td>100% of base speed (e.g., 40 km/h)</td></tr>"
                + "<tr><td><b>\u25CF Moderate Traffic</b></td><td>75% of base speed (e.g., 30 km/h)</td></tr>"
                + "<tr><td><b>\u25CF Heavy Traffic</b></td><td>40% of base speed (e.g., 16 km/h)</td></tr>"
                + "</table></html>");
        formulaCard.add(fTitle);
        formulaCard.add(Box.createVerticalStrut(8));
        formulaCard.add(fEq);
        formulaCard.add(Box.createVerticalStrut(8));
        formulaCard.add(fTable);

        RoundedPanel techCard = new RoundedPanel(14, CARD_BG, CARD_BORDER);
        techCard.setLayout(new BoxLayout(techCard, BoxLayout.Y_AXIS));
        techCard.setBorder(new EmptyBorder(16, 20, 16, 20));

        JLabel tTitle = new JLabel("Technologies & Concepts Used");
        tTitle.setFont(FONT_SECTION);
        tTitle.setForeground(NAVY_DARK);
        JLabel tList = new JLabel("<html>"
                + "\u2022 <b>Language:</b> Java (Standard JDK 21)<br>"
                + "\u2022 <b>GUI Toolkit:</b> Java Swing &amp; Java2D Graphics<br>"
                + "\u2022 <b>OOP:</b> Encapsulation &amp; Modular Classes<br>"
                + "\u2022 <b>Libraries:</b> javax.swing, java.awt, java.time<br>"
                + "\u2022 <b>IDE:</b> Visual Studio Code (runs offline)"
                + "</html>");
        tList.setFont(FONT_BODY);
        techCard.add(tTitle);
        techCard.add(Box.createVerticalStrut(8));
        techCard.add(tList);

        midRow.add(formulaCard);
        midRow.add(techCard);

        // Class Architecture Card
        RoundedPanel archCard = new RoundedPanel(14, CARD_BG, CARD_BORDER);
        archCard.setLayout(new BoxLayout(archCard, BoxLayout.Y_AXIS));
        archCard.setBorder(new EmptyBorder(16, 20, 16, 20));
        archCard.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel aTitle = new JLabel("Java Project Structure (7 Modular Classes)");
        aTitle.setFont(FONT_SECTION);
        aTitle.setForeground(NAVY_DARK);

        String[][] classes = {
                {"Main.java", "Application entry point. Creates sample routes/buses and launches the Swing GUI."},
                {"BusStop.java", "Encapsulates details of a single bus stop (name, distance from origin, landmark)."},
                {"BusRoute.java", "Stores an ordered list of stops and provides route formatting & distance helpers."},
                {"Bus.java", "Stores bus info and live simulated position, current stop index, and status."},
                {"ArrivalPredictor.java", "Performs traffic-based speed adjustment, input validation, and ETA calculations."},
                {"BusSimulation.java", "Uses a Swing Timer to smoothly move the bus along its route in demo mode."},
                {"BusTrackingGUI.java", "Builds the modern Swing dashboard, route visualizer, controls, and ETA result card."}
        };

        JPanel classGrid = new JPanel(new GridLayout(0, 1, 0, 6));
        classGrid.setOpaque(false);
        classGrid.setAlignmentX(Component.LEFT_ALIGNMENT);

        for (String[] row : classes) {
            JPanel line = new JPanel(new BorderLayout(12, 0));
            line.setBackground(new Color(248, 250, 252));
            line.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(CARD_BORDER, 1, true),
                    new EmptyBorder(7, 12, 7, 12)
            ));
            JLabel cname = new JLabel(row[0]);
            cname.setFont(new Font(Font.MONOSPACED, Font.BOLD, 12));
            cname.setForeground(PRIMARY_BLUE);
            cname.setPreferredSize(new Dimension(170, 18));

            JLabel cdesc = new JLabel(row[1]);
            cdesc.setFont(FONT_SMALL);
            cdesc.setForeground(TEXT_SECONDARY);

            line.add(cname, BorderLayout.WEST);
            line.add(cdesc, BorderLayout.CENTER);
            classGrid.add(line);
        }

        archCard.add(aTitle);
        archCard.add(Box.createVerticalStrut(10));
        archCard.add(classGrid);

        page.add(purpose);
        page.add(Box.createVerticalStrut(16));
        page.add(midRow);
        page.add(Box.createVerticalStrut(16));
        page.add(archCard);
        page.add(Box.createVerticalGlue());

        return wrapScroll(page);
    }

    // =========================================================================
    //  EVENT HANDLERS & STATE MANAGEMENT
    // =========================================================================
    private void populateInitialState() {
        updatingCombos = true;
        if (!buses.isEmpty()) {
            busComboBox.setSelectedIndex(0);
            populateDestinationsFor(buses.get(0));
            baseSpeedField.setText(formatSpeedInput(buses.get(0).getDefaultBaseSpeedKmH()));
        }
        updatingCombos = false;

        updateTrafficButtonsUI();
        updateSelectedBusMetadata();
        updateEffectiveSpeedPreview();
        refreshTrackingUI();
        refreshDashboardUI();
    }

    private void populateDestinationsFor(Bus bus) {
        destinationComboBox.removeAllItems();
        if (bus == null) {
            return;
        }
        BusRoute route = bus.getRoute();
        for (BusStop stop : route.getStops()) {
            destinationComboBox.addItem(stop);
        }
        // Default to final destination (e.g., AMC Engineering College)
        if (route.getStopCount() > 0) {
            destinationComboBox.setSelectedIndex(route.getStopCount() - 1);
        }
    }

    private Bus getSelectedBus() {
        return (Bus) busComboBox.getSelectedItem();
    }

    private BusStop getSelectedDestination() {
        return (BusStop) destinationComboBox.getSelectedItem();
    }

    private void handleBusSelectionChanged() {
        Bus bus = getSelectedBus();
        if (bus == null) {
            return;
        }
        // Stop any running simulation on previous bus for clear demo control
        if (simulation.isRunning()) {
            simulation.stop();
        }
        updatingCombos = true;
        populateDestinationsFor(bus);
        baseSpeedField.setText(formatSpeedInput(bus.getDefaultBaseSpeedKmH()));
        updatingCombos = false;

        clearPredictionDisplay();
        updateSelectedBusMetadata();
        updateEffectiveSpeedPreview();
        refreshTrackingUI();
        refreshDashboardUI();
    }

    private void handleDestinationChanged() {
        if (hasPrediction) {
            predictionStale = true;
            resAutoNote.setText("Destination changed \u2014 click Predict Arrival Time");
            resAutoNote.setForeground(AMBER);
        }
        refreshTrackingUI();
    }

    private void setTrafficCondition(ArrivalPredictor.TrafficCondition condition) {
        this.selectedTraffic = condition;
        this.simulation.setTrafficCondition(condition);
        updateTrafficButtonsUI();
        updateEffectiveSpeedPreview();
        refreshDashboardUI();

        if (hasPrediction) {
            if (simulation.isRunning()) {
                recalculatePredictionSilently();
            } else {
                predictionStale = true;
                resAutoNote.setText("Traffic changed \u2014 click Predict Arrival Time to update");
                resAutoNote.setForeground(AMBER);
            }
        }
    }

    private void handlePredictEta() {
        Bus bus = getSelectedBus();
        BusStop destination = getSelectedDestination();

        if (bus == null) {
            showError("Please select a bus before predicting arrival time.");
            return;
        }
        if (destination == null) {
            showError("Please select a destination bus stop.");
            return;
        }

        double baseSpeed;
        String rawSpeed = baseSpeedField.getText().trim();
        if (rawSpeed.isEmpty()) {
            showError("Base speed cannot be empty.\nPlease enter a positive number (e.g., 40).");
            baseSpeedField.requestFocusInWindow();
            return;
        }
        try {
            baseSpeed = Double.parseDouble(rawSpeed);
        } catch (NumberFormatException ex) {
            showError("Invalid base speed: \"" + rawSpeed + "\".\nPlease enter a valid number such as 35 or 40.");
            baseSpeedField.requestFocusInWindow();
            return;
        }

        try {
            ArrivalPredictor.PredictionResult result = predictor.predict(bus, destination, selectedTraffic, baseSpeed);
            displayPredictionResult(result, false);
        } catch (IllegalArgumentException ex) {
            showError(ex.getMessage());
        }
    }

    private void recalculatePredictionSilently() {
        Bus bus = getSelectedBus();
        BusStop destination = getSelectedDestination();
        if (bus == null || destination == null) {
            return;
        }
        double baseSpeed;
        try {
            baseSpeed = Double.parseDouble(baseSpeedField.getText().trim());
        } catch (NumberFormatException ex) {
            return;
        }
        if (baseSpeed <= 0 || baseSpeed > 120 || bus.hasPassedStop(destination)) {
            return;
        }
        try {
            ArrivalPredictor.PredictionResult result = predictor.predict(bus, destination, selectedTraffic, baseSpeed);
            displayPredictionResult(result, simulation.isRunning());
        } catch (IllegalArgumentException ignored) {
            // Keep UI stable during live updates
        }
    }

    private void displayPredictionResult(ArrivalPredictor.PredictionResult result, boolean autoUpdated) {
        this.hasPrediction = true;
        this.predictionStale = false;

        resHeaderBusLabel.setText("ETA PREDICTION  \u2022  " + result.getBusNumber());

        ArrivalPredictor.TrafficCondition tc = result.getTrafficCondition();
        Color badgeFg = (tc == ArrivalPredictor.TrafficCondition.LOW) ? GREEN
                : (tc == ArrivalPredictor.TrafficCondition.MODERATE ? AMBER : RED);
        Color badgeBg = (tc == ArrivalPredictor.TrafficCondition.LOW) ? GREEN_BG
                : (tc == ArrivalPredictor.TrafficCondition.MODERATE ? AMBER_BG : RED_BG);
        resTrafficBadge.update(tc.getDisplayName(), badgeFg, badgeBg);

        resHeadlineEta.setText(result.getFormattedEta());
        resHeadlineEta.setForeground(result.isAlreadyArrived() ? GREEN : NAVY_DARK);
        resClockEta.setText(result.isAlreadyArrived() ? "Arrived" : result.getFormattedArrivalClock());

        if (autoUpdated) {
            resAutoNote.setText("Auto-updating with simulated tracking");
            resAutoNote.setForeground(GREEN);
        } else {
            resAutoNote.setText("Calculated at " + result.getCalculatedAt().format(HEADER_CLOCK_FMT));
            resAutoNote.setForeground(TEXT_SECONDARY);
        }

        resBusNumber.setText(result.getBusNumber());
        resDestination.setText(result.getDestinationName());
        resRemainingDist.setText(String.format("%.2f KM", result.getRemainingDistanceKm()));
        resAvgSpeed.setText(String.format("%.1f KM/H", result.getEstimatedSpeedKmH()));
        resTrafficText.setText(tc.getShortName() + " (" + Math.round(tc.getSpeedFactor() * 100) + "%)");
        resTrafficText.setForeground(badgeFg);
        resFormulaText.setText(result.isAlreadyArrived() ? "Distance = 0.00 km" : result.getFormattedFormula());

        comparisonPanel.updateData(result.getRemainingDistanceKm(), result.getBaseSpeedKmH(), tc, predictor);
        resultStateLayout.show(resultCardBody, "RESULT");
    }

    private void clearPredictionDisplay() {
        this.hasPrediction = false;
        this.predictionStale = false;
        resultStateLayout.show(resultCardBody, "EMPTY");
    }

    private void handleStartSimulation() {
        Bus bus = getSelectedBus();
        if (bus == null) {
            showError("Please select a bus to simulate.");
            return;
        }
        simulation.setTrafficCondition(selectedTraffic);
        simulation.start(bus);
    }

    private void handleStopSimulation() {
        simulation.stop();
        refreshTrackingUI();
        refreshDashboardUI();
    }

    private void handleReset() {
        Bus bus = getSelectedBus();
        simulation.reset(bus);

        selectedTraffic = ArrivalPredictor.TrafficCondition.MODERATE;
        simulation.setTrafficCondition(selectedTraffic);
        updateTrafficButtonsUI();

        if (bus != null) {
            updatingCombos = true;
            baseSpeedField.setText(formatSpeedInput(bus.getDefaultBaseSpeedKmH()));
            if (bus.getRoute().getStopCount() > 0) {
                destinationComboBox.setSelectedIndex(bus.getRoute().getStopCount() - 1);
            }
            updatingCombos = false;
        }

        clearPredictionDisplay();
        updateEffectiveSpeedPreview();
        refreshTrackingUI();
        refreshDashboardUI();
        simBannerLabel.setText("Status: Reset to Origin");
        simBannerLabel.setForeground(ROYAL_BLUE);
    }

    private void selectBusAndOpenPredictor(Bus bus) {
        if (bus == null) {
            return;
        }
        switchPage(PAGE_PREDICTION);
        if (getSelectedBus() != bus) {
            busComboBox.setSelectedItem(bus);
        } else {
            refreshTrackingUI();
        }
    }

    // ---- SimulationListener Callbacks ----
    @Override
    public void onSimulationTick(Bus bus) {
        refreshTrackingUI();
        refreshDashboardUI();

        if (hasPrediction && !predictionStale && bus == getSelectedBus()) {
            BusStop dest = getSelectedDestination();
            if (dest != null && !bus.hasPassedStop(dest)) {
                recalculatePredictionSilently();
            }
        }
    }

    @Override
    public void onBusArrived(Bus bus) {
        refreshTrackingUI();
        refreshDashboardUI();
        if (hasPrediction && bus == getSelectedBus()) {
            recalculatePredictionSilently();
        }
        simBannerLabel.setText("Status: Arrived at " + bus.getRoute().getDestination().getName());
        simBannerLabel.setForeground(GREEN);
        JOptionPane.showMessageDialog(
                this,
                "Bus " + bus.getBusNumber() + " has reached the final stop:\n"
                        + bus.getRoute().getDestination().getName()
                        + "\n\n(Simulated trip complete. Click Start Simulation or Reset to run again.)",
                "Simulation Complete",
                JOptionPane.INFORMATION_MESSAGE
        );
    }

    @Override
    public void onSimulationStateChanged(boolean running, Bus bus) {
        startSimButton.setEnabled(!running);
        stopSimButton.setEnabled(running);

        if (running && bus != null) {
            headerTrackingBadge.update("Active: " + bus.getBusNumber(), GREEN, GREEN_BG);
            simBannerLabel.setText("Status: Running (Simulated)");
            simBannerLabel.setForeground(GREEN);
        } else {
            headerTrackingBadge.update("Simulation Idle", TEXT_SECONDARY, new Color(226, 232, 240));
            if (bus != null && bus.isAtEndOfRoute()) {
                simBannerLabel.setText("Status: Arrived at Terminus");
                simBannerLabel.setForeground(GREEN);
            } else if (bus != null && bus.getCurrentPositionKm() > 0.01) {
                simBannerLabel.setText("Status: Stopped (Simulated)");
                simBannerLabel.setForeground(AMBER);
            } else {
                simBannerLabel.setText("Status: Ready");
                simBannerLabel.setForeground(ROYAL_BLUE);
            }
        }
        refreshDashboardUI();
    }

    // ---- UI Refresh Helpers ----
    private void updateSelectedBusMetadata() {
        Bus bus = getSelectedBus();
        if (bus == null) {
            busMetaRouteLabel.setText("Route: -");
            busMetaDriverLabel.setText("Driver: -");
            busMetaStopsLabel.setText("Total Distance: -");
            return;
        }
        busMetaRouteLabel.setText(bus.getRoute().getRouteId() + ": " + bus.getRoute().getRouteName());
        busMetaDriverLabel.setText("Driver: " + bus.getDriverName() + "  |  Seats: " + bus.getCapacity());
        busMetaStopsLabel.setText(String.format("Total Distance: %.1f km  |  %d stops",
                bus.getRoute().getTotalDistanceKm(), bus.getRoute().getStopCount()));
    }

    private void updateTrafficButtonsUI() {
        trafficLowBtn.setSelected(selectedTraffic == ArrivalPredictor.TrafficCondition.LOW);
        trafficModBtn.setSelected(selectedTraffic == ArrivalPredictor.TrafficCondition.MODERATE);
        trafficHeavyBtn.setSelected(selectedTraffic == ArrivalPredictor.TrafficCondition.HEAVY);
    }

    private void updateEffectiveSpeedPreview() {
        if (baseSpeedField == null || effectiveSpeedPreviewLabel == null) {
            return;
        }
        try {
            double base = Double.parseDouble(baseSpeedField.getText().trim());
            if (base > 0 && base <= 120) {
                double eff = predictor.calculateEstimatedSpeed(base, selectedTraffic);
                effectiveSpeedPreviewLabel.setText(String.format("Eff: %.1f km/h", eff));
                effectiveSpeedPreviewLabel.setForeground(ROYAL_BLUE);
            } else {
                effectiveSpeedPreviewLabel.setText("Invalid range");
                effectiveSpeedPreviewLabel.setForeground(RED);
            }
        } catch (NumberFormatException e) {
            effectiveSpeedPreviewLabel.setText("Enter number");
            effectiveSpeedPreviewLabel.setForeground(RED);
        }
    }

    private void refreshTrackingUI() {
        Bus bus = getSelectedBus();
        BusStop dest = getSelectedDestination();
        if (bus == null) {
            return;
        }
        routeMapPanel.setData(bus, dest);

        trackCurrentLocVal.setText(shorten(bus.getCurrentLocationLabel(), 26));
        trackCurrentLocVal.setToolTipText(bus.getCurrentLocationLabel());

        BusStop next = bus.getNextStop();
        trackNextStopVal.setText(next != null ? next.getName() : "Terminus Reached");

        if (dest != null) {
            if (bus.hasPassedStop(dest)) {
                trackRemainingDistVal.setText("Already Passed");
                trackRemainingDistVal.setForeground(RED);
            } else if (bus.hasReachedStop(dest)) {
                trackRemainingDistVal.setText("0.00 km (Arrived)");
                trackRemainingDistVal.setForeground(GREEN);
            } else {
                trackRemainingDistVal.setText(String.format("%.2f km", bus.getRemainingDistanceTo(dest)));
                trackRemainingDistVal.setForeground(PRIMARY_BLUE);
            }
        } else {
            trackRemainingDistVal.setText("-");
        }

        trackStatusVal.setText(bus.getStatus());
        String st = bus.getStatus();
        if (Bus.STATUS_MOVING.equals(st) || Bus.STATUS_ARRIVED.equals(st)) {
            trackStatusVal.setForeground(GREEN);
        } else if (Bus.STATUS_STOPPED.equals(st)) {
            trackStatusVal.setForeground(AMBER);
        } else {
            trackStatusVal.setForeground(ROYAL_BLUE);
        }
    }

    private void refreshDashboardUI() {
        if (kpiTrackingVal == null) {
            return;
        }
        boolean running = simulation.isRunning();
        Bus active = simulation.getActiveBus();

        if (running && active != null) {
            kpiTrackingVal.setText("Active");
            kpiTrackingVal.setForeground(GREEN);
            kpiTrackingSub.setText("Simulating " + active.getBusNumber());
        } else if (active != null && active.isAtEndOfRoute()) {
            kpiTrackingVal.setText("Arrived");
            kpiTrackingVal.setForeground(PRIMARY_BLUE);
            kpiTrackingSub.setText(active.getBusNumber() + " at terminus");
        } else if (active != null && active.getCurrentPositionKm() > 0.01) {
            kpiTrackingVal.setText("Paused");
            kpiTrackingVal.setForeground(AMBER);
            kpiTrackingSub.setText(active.getBusNumber() + " stopped");
        } else {
            kpiTrackingVal.setText("Idle");
            kpiTrackingVal.setForeground(NAVY_DARK);
            kpiTrackingSub.setText("Ready to start simulation");
        }

        kpiTrafficVal.setText(selectedTraffic.getShortName());
        kpiTrafficSub.setText(Math.round(selectedTraffic.getSpeedFactor() * 100) + "% of base speed");
        if (selectedTraffic == ArrivalPredictor.TrafficCondition.LOW) {
            kpiTrafficVal.setForeground(GREEN);
        } else if (selectedTraffic == ArrivalPredictor.TrafficCondition.MODERATE) {
            kpiTrafficVal.setForeground(AMBER);
        } else {
            kpiTrafficVal.setForeground(RED);
        }

        for (FleetRowRefs refs : fleetRows) {
            Bus b = refs.bus;
            if (refs.bus != null) {
                refs.locationLabel.setText(shorten(b.getCurrentLocationLabel(), 24)
                        + String.format(" (%.1f/%.0f km)", b.getCurrentPositionKm(), b.getRoute().getTotalDistanceKm()));
                refs.locationLabel.setToolTipText(b.getCurrentLocationLabel());
            }
            refs.progressBar.setValue((int) Math.round(b.getProgressPercent()));

            String s = b.getStatus();
            if (Bus.STATUS_MOVING.equals(s) || Bus.STATUS_ARRIVED.equals(s)) {
                refs.statusBadge.update(s, GREEN, GREEN_BG);
            } else if (Bus.STATUS_STOPPED.equals(s)) {
                refs.statusBadge.update(s, AMBER, AMBER_BG);
            } else {
                refs.statusBadge.update(s, ROYAL_BLUE, SKY_LIGHT);
            }
        }
    }

    private void switchPage(String pageKey) {
        cardLayout.show(contentCards, pageKey);

        navDashboard.setActive(PAGE_DASHBOARD.equals(pageKey));
        navPrediction.setActive(PAGE_PREDICTION.equals(pageKey));
        navRoutes.setActive(PAGE_ROUTES.equals(pageKey));
        navAbout.setActive(PAGE_ABOUT.equals(pageKey));

        switch (pageKey) {
            case PAGE_DASHBOARD:
                headerTitleLabel.setText("Intelligent Bus Arrival Time Prediction System");
                headerSubtitleLabel.setText("Dashboard overview \u2022 Fleet summary & live simulation status");
                refreshDashboardUI();
                break;
            case PAGE_PREDICTION:
                headerTitleLabel.setText("Live Bus Tracking & ETA Prediction");
                headerSubtitleLabel.setText("Select bus, destination stop, traffic condition, and run simulation");
                refreshTrackingUI();
                break;
            case PAGE_ROUTES:
                headerTitleLabel.setText("Bus Routes & Stops Directory");
                headerSubtitleLabel.setText("Predefined Bengaluru routes with cumulative distances and assigned buses");
                break;
            case PAGE_ABOUT:
                headerTitleLabel.setText("About Project");
                headerSubtitleLabel.setText("System architecture, ETA prediction formula, and college demo notes");
                break;
            default:
                break;
        }
    }

    private void startClock() {
        clockLabel.setText(LocalTime.now().format(HEADER_CLOCK_FMT));
        clockTimer = new Timer(1000, e -> clockLabel.setText(LocalTime.now().format(HEADER_CLOCK_FMT)));
        clockTimer.start();
    }

    private void confirmAndExit() {
        int choice = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to exit the Intelligent Bus Arrival Time Prediction System?",
                "Confirm Exit",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE
        );
        if (choice == JOptionPane.YES_OPTION) {
            simulation.stop();
            if (clockTimer != null) {
                clockTimer.stop();
            }
            dispose();
            System.exit(0);
        }
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Input Validation Error", JOptionPane.ERROR_MESSAGE);
    }

    private int countUniqueRoutes() {
        List<String> ids = new ArrayList<>();
        for (Bus b : buses) {
            String id = b.getRoute().getRouteId();
            if (!ids.contains(id)) {
                ids.add(id);
            }
        }
        return ids.size();
    }

    private int countTotalStops() {
        int sum = 0;
        for (Bus b : buses) {
            sum += b.getRoute().getStopCount();
        }
        return sum;
    }

    private String formatSpeedInput(double speed) {
        return (speed == Math.floor(speed)) ? String.valueOf((int) speed) : String.format("%.1f", speed);
    }

    private String shorten(String text, int maxLen) {
        if (text == null || text.length() <= maxLen) {
            return text;
        }
        return text.substring(0, maxLen - 1) + "\u2026";
    }

    private JLabel createFieldLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(FONT_SMALL_BOLD);
        l.setForeground(NAVY_MID);
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        return l;
    }

    private void styleComboBox(JComboBox<?> combo) {
        combo.setFont(FONT_BODY_BOLD);
        combo.setForeground(TEXT_PRIMARY);
        combo.setBackground(Color.WHITE);
        combo.setAlignmentX(Component.LEFT_ALIGNMENT);
        combo.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        combo.setPreferredSize(new Dimension(280, 36));
        combo.setBorder(BorderFactory.createLineBorder(CARD_BORDER, 1, true));
    }

    private JScrollPane wrapScroll(JComponent comp) {
        JScrollPane sp = new JScrollPane(comp);
        sp.setBorder(null);
        sp.setBackground(CANVAS_BG);
        sp.getViewport().setBackground(CANVAS_BG);
        sp.getVerticalScrollBar().setUnitIncrement(16);
        sp.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        return sp;
    }

    // =========================================================================
    //  JAVA2D VECTOR ICON HELPERS (Crisp at any DPI, no broken emojis!)
    // =========================================================================
    private static void paintBusGlyph(Graphics2D g2, int x, int y, int w, int h, Color color) {
        g2.setColor(color);
        g2.fillRoundRect(x, y, w, h - 4, 5, 5);
        g2.setColor(NAVY_DARK);
        int winW = Math.max(4, (w - 8) / 2);
        g2.fillRoundRect(x + 3, y + 3, winW, Math.max(4, h / 3), 2, 2);
        g2.fillRoundRect(x + 5 + winW, y + 3, winW, Math.max(4, h / 3), 2, 2);
        g2.setColor(color);
        g2.fillOval(x + 2, y + h - 5, 5, 5);
        g2.fillOval(x + w - 7, y + h - 5, 5, 5);
    }

    private static void paintIcon(Graphics2D g2, String type, int x, int y, int size, Color color) {
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(color);
        Stroke oldStroke = g2.getStroke();
        g2.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

        switch (type) {
            case "dashboard": {
                int half = (size - 4) / 2;
                g2.fillRoundRect(x, y, half, half, 3, 3);
                g2.fillRoundRect(x + half + 4, y, half, half, 3, 3);
                g2.fillRoundRect(x, y + half + 4, half, half, 3, 3);
                g2.fillRoundRect(x + half + 4, y + half + 4, half, half, 3, 3);
                break;
            }
            case "predict":
            case "clock": {
                g2.drawOval(x + 1, y + 1, size - 2, size - 2);
                int cx = x + size / 2;
                int cy = y + size / 2;
                g2.drawLine(cx, cy, cx, cy - size / 4);
                g2.drawLine(cx, cy, cx + size / 4, cy + 2);
                break;
            }
            case "routes":
            case "route": {
                g2.fillOval(x + 1, y + size - 7, 6, 6);
                g2.fillOval(x + size - 7, y + 1, 6, 6);
                g2.drawLine(x + 4, y + size - 4, x + size / 2, y + size / 2);
                g2.drawLine(x + size / 2, y + size / 2, x + size - 4, y + 4);
                break;
            }
            case "about": {
                g2.drawOval(x + 1, y + 1, size - 2, size - 2);
                int cx = x + size / 2;
                g2.fillOval(cx - 1, y + 4, 2, 2);
                g2.drawLine(cx, y + 8, cx, y + size - 5);
                break;
            }
            case "exit": {
                g2.drawLine(x + 2, y + 2, x + size / 2, y + 2);
                g2.drawLine(x + 2, y + 2, x + 2, y + size - 2);
                g2.drawLine(x + 2, y + size - 2, x + size / 2, y + size - 2);
                int cy = y + size / 2;
                g2.drawLine(x + size / 2 - 2, cy, x + size - 2, cy);
                g2.drawLine(x + size - 6, cy - 4, x + size - 2, cy);
                g2.drawLine(x + size - 6, cy + 4, x + size - 2, cy);
                break;
            }
            case "bus": {
                g2.drawRoundRect(x + 2, y + 2, size - 4, size - 6, 4, 4);
                g2.drawLine(x + 2, y + size / 2, x + size - 2, y + size / 2);
                g2.fillOval(x + 4, y + size - 5, 3, 3);
                g2.fillOval(x + size - 7, y + size - 5, 3, 3);
                break;
            }
            case "signal": {
                int cx = x + size / 2;
                int cy = y + size / 2 + 2;
                g2.fillOval(cx - 2, cy - 2, 4, 4);
                g2.drawArc(cx - 6, cy - 6, 12, 12, 30, 120);
                g2.drawArc(cx - 9, cy - 9, 18, 18, 30, 120);
                break;
            }
            case "traffic": {
                g2.drawRoundRect(x + 4, y + 1, size - 8, size - 2, 4, 4);
                int cx = x + size / 2 - 2;
                g2.fillOval(cx, y + 4, 4, 4);
                g2.fillOval(cx, y + 9, 4, 4);
                g2.fillOval(cx, y + 14, 4, 4);
                break;
            }
            default:
                break;
        }
        g2.setStroke(oldStroke);
    }

    // =========================================================================
    //  CUSTOM SWING COMPONENTS
    // =========================================================================
    private static class FleetRowRefs {
        final Bus bus;
        final JPanel panel;
        final JLabel locationLabel;
        final JProgressBar progressBar;
        final StatusBadge statusBadge;

        FleetRowRefs(Bus bus, JPanel panel, JLabel locationLabel,
                     JProgressBar progressBar, StatusBadge statusBadge) {
            this.bus = bus;
            this.panel = panel;
            this.locationLabel = locationLabel;
            this.progressBar = progressBar;
            this.statusBadge = statusBadge;
        }
    }

    private static class RoundedPanel extends JPanel {
        private final int radius;
        private final Color fillColor;
        private final Color borderColor;
        private Color gradStart;
        private Color gradEnd;
        private boolean topRoundedOnly = false;

        RoundedPanel(int radius, Color fillColor, Color borderColor) {
            this.radius = radius;
            this.fillColor = fillColor;
            this.borderColor = borderColor;
            setOpaque(false);
        }

        void setGradient(Color start, Color end) {
            this.gradStart = start;
            this.gradEnd = end;
        }

        void setTopRoundedOnly(boolean topOnly) {
            this.topRoundedOnly = topOnly;
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            Shape shape;
            if (topRoundedOnly) {
                Path2D p = new Path2D.Float();
                p.moveTo(0, getHeight());
                p.lineTo(0, radius);
                p.quadTo(0, 0, radius, 0);
                p.lineTo(getWidth() - radius, 0);
                p.quadTo(getWidth(), 0, getWidth(), radius);
                p.lineTo(getWidth(), getHeight());
                p.closePath();
                shape = p;
            } else {
                shape = new RoundRectangle2D.Float(0, 0, getWidth() - 1, getHeight() - 1, radius, radius);
            }

            if (gradStart != null && gradEnd != null) {
                g2.setPaint(new GradientPaint(0, 0, gradStart, getWidth(), getHeight(), gradEnd));
            } else {
                g2.setColor(fillColor);
            }
            g2.fill(shape);

            if (borderColor != null) {
                g2.setColor(borderColor);
                g2.setStroke(new BasicStroke(1f));
                g2.draw(shape);
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }

    private static class StatusBadge extends JPanel {
        private final JLabel label;
        private Color fg;
        private Color bg;

        StatusBadge(String text, Color fg, Color bg) {
            this.fg = fg;
            this.bg = bg;
            setOpaque(false);
            setLayout(new FlowLayout(FlowLayout.CENTER, 0, 4));
            setBorder(new EmptyBorder(0, 18, 0, 10));
            label = new JLabel(text);
            label.setFont(new Font(FONT_FAMILY, Font.BOLD, 10));
            label.setForeground(fg);
            add(label);
        }

        void update(String text, Color fg, Color bg) {
            this.fg = fg;
            this.bg = bg;
            label.setText(text);
            label.setForeground(fg);
            revalidate();
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(bg);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), getHeight(), getHeight());
            g2.setColor(fg);
            g2.fillOval(9, getHeight() / 2 - 3, 6, 6);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    private static class StyledButton extends JButton {
        private Color baseBg;
        private Color hoverBg;
        private Color borderColor;
        private boolean hovered = false;

        StyledButton(String text, Color bg, Color fg) {
            super(text);
            this.baseBg = bg;
            this.hoverBg = bg.darker();
            setForeground(fg);
            setFont(FONT_BODY_BOLD);
            setFocusPainted(false);
            setBorderPainted(false);
            setContentAreaFilled(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setBorder(new EmptyBorder(8, 16, 8, 16));

            addMouseListener(new MouseAdapter() {
                @Override public void mouseEntered(MouseEvent e) { hovered = true; repaint(); }
                @Override public void mouseExited(MouseEvent e) { hovered = false; repaint(); }
            });
        }

        void setHoverColor(Color hoverBg) {
            this.hoverBg = hoverBg;
        }

        void setBorderColor(Color borderColor) {
            this.borderColor = borderColor;
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            Color fill;
            if (!isEnabled()) {
                fill = new Color(226, 232, 240);
            } else if (getModel().isPressed()) {
                fill = hoverBg.darker();
            } else if (hovered) {
                fill = hoverBg;
            } else {
                fill = baseBg;
            }

            g2.setColor(fill);
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);

            if (borderColor != null) {
                g2.setColor(borderColor);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);
            }

            // Draw crisp centered text manually so disabled text stays clearly legible
            g2.setFont(getFont());
            g2.setColor(isEnabled() ? getForeground() : TEXT_MUTED);
            FontMetrics fm = g2.getFontMetrics();
            String label = getText();
            int tx = (getWidth() - fm.stringWidth(label)) / 2;
            int ty = (getHeight() + fm.getAscent() - fm.getDescent()) / 2;
            g2.drawString(label, tx, ty);
            g2.dispose();
        }
    }

    private static class NavButton extends JButton {
        private final String iconType;
        private boolean active = false;
        private boolean hovered = false;
        private boolean exitStyle = false;

        NavButton(String text, String iconType) {
            super(text);
            this.iconType = iconType;
            setFont(new Font(FONT_FAMILY, Font.BOLD, 13));
            setForeground(new Color(203, 224, 245));
            setHorizontalAlignment(SwingConstants.LEFT);
            setFocusPainted(false);
            setBorderPainted(false);
            setContentAreaFilled(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setBorder(new EmptyBorder(11, 42, 11, 12));
            setAlignmentX(Component.LEFT_ALIGNMENT);
            setMaximumSize(new Dimension(210, 42));
            setPreferredSize(new Dimension(210, 42));

            addMouseListener(new MouseAdapter() {
                @Override public void mouseEntered(MouseEvent e) { hovered = true; repaint(); }
                @Override public void mouseExited(MouseEvent e) { hovered = false; repaint(); }
            });
        }

        void setActive(boolean active) {
            this.active = active;
            setForeground(active ? Color.WHITE : new Color(195, 218, 242));
            repaint();
        }

        void setExitStyle(boolean exitStyle) {
            this.exitStyle = exitStyle;
            setForeground(exitStyle ? new Color(252, 165, 165) : new Color(195, 218, 242));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            if (active) {
                g2.setColor(NAVY_MID);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                g2.setColor(SKY_ACCENT);
                g2.fillRoundRect(0, 8, 4, getHeight() - 16, 4, 4);
            } else if (hovered) {
                g2.setColor(exitStyle ? new Color(127, 29, 29, 130) : NAVY_HOVER);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
            }

            Color iconCol = exitStyle ? new Color(252, 165, 165)
                    : (active ? SKY_ACCENT : new Color(155, 190, 224));
            paintIcon(g2, iconType, 14, (getHeight() - 16) / 2, 16, iconCol);

            g2.dispose();
            super.paintComponent(g);
        }
    }

    private static class TrafficOptionButton extends JButton {
        private final ArrivalPredictor.TrafficCondition condition;
        private final Color dotColor;
        private final Color softBg;
        private boolean selected = false;
        private boolean hovered = false;

        TrafficOptionButton(ArrivalPredictor.TrafficCondition condition, Color dotColor, Color softBg) {
            this.condition = condition;
            this.dotColor = dotColor;
            this.softBg = softBg;
            setFocusPainted(false);
            setBorderPainted(false);
            setContentAreaFilled(false);
            setPreferredSize(new Dimension(80, 62));
            setMinimumSize(new Dimension(68, 62));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setToolTipText(condition.getDescription() + " (" + Math.round(condition.getSpeedFactor() * 100) + "% speed)");

            addMouseListener(new MouseAdapter() {
                @Override public void mouseEntered(MouseEvent e) { hovered = true; repaint(); }
                @Override public void mouseExited(MouseEvent e) { hovered = false; repaint(); }
            });
        }

        @Override
        public void setSelected(boolean selected) {
            super.setSelected(selected);
            this.selected = selected;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            Color bg = selected ? softBg : (hovered ? new Color(241, 245, 249) : new Color(248, 250, 252));
            Color border = selected ? dotColor : CARD_BORDER;

            g2.setColor(bg);
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);
            g2.setColor(border);
            g2.setStroke(new BasicStroke(selected ? 2f : 1f));
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);

            // Indicator dot
            g2.setColor(dotColor);
            g2.fillOval(getWidth() / 2 - 5, 11, 10, 10);

            // Label
            g2.setFont(FONT_SMALL_BOLD);
            g2.setColor(selected ? NAVY_DARK : TEXT_PRIMARY);
            String title = condition.getShortName();
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(title, (getWidth() - fm.stringWidth(title)) / 2, 37);

            // Speed Factor
            g2.setFont(new Font(FONT_FAMILY, Font.PLAIN, 10));
            g2.setColor(selected ? dotColor : TEXT_MUTED);
            String pct = Math.round(condition.getSpeedFactor() * 100) + "% spd";
            FontMetrics fm2 = g2.getFontMetrics();
            g2.drawString(pct, (getWidth() - fm2.stringWidth(pct)) / 2, 52);

            g2.dispose();
        }
    }

    /**
     * JPanel that always matches the JScrollPane viewport width so cards never clip horizontally.
     */
    private static class ScrollablePanel extends JPanel implements Scrollable {
        @Override
        public Dimension getPreferredScrollableViewportSize() {
            return getPreferredSize();
        }

        @Override
        public int getScrollableUnitIncrement(Rectangle visibleRect, int orientation, int direction) {
            return 16;
        }

        @Override
        public int getScrollableBlockIncrement(Rectangle visibleRect, int orientation, int direction) {
            return Math.max(visibleRect.height - 32, 32);
        }

        @Override
        public boolean getScrollableTracksViewportWidth() {
            return true;
        }

        @Override
        public boolean getScrollableTracksViewportHeight() {
            return false;
        }
    }

    /**
     * Custom painted route progress visualizer with animated bus position.
     */
    private static class RouteMapPanel extends JPanel {
        private Bus bus;
        private BusStop destination;

        RouteMapPanel() {
            setOpaque(false);
        }

        void setData(Bus bus, BusStop destination) {
            this.bus = bus;
            this.destination = destination;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (bus == null) {
                return;
            }
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            BusRoute route = bus.getRoute();
            double totalKm = route.getTotalDistanceKm();
            int padX = 56;
            int trackY = 66;
            int trackW = Math.max(100, getWidth() - padX * 2);

            // Background rounded canvas strip
            g2.setColor(new Color(248, 251, 255));
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
            g2.setColor(new Color(226, 236, 248));
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 12, 12);

            // Track base line
            g2.setStroke(new BasicStroke(6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.setColor(new Color(203, 213, 225));
            g2.drawLine(padX, trackY, padX + trackW, trackY);

            // Highlight progress line
            double progressRatio = (totalKm > 0) ? Math.min(1.0, bus.getCurrentPositionKm() / totalKm) : 0.0;
            int busX = padX + (int) Math.round(progressRatio * trackW);

            g2.setPaint(new GradientPaint(padX, trackY, SKY_ACCENT, Math.max(padX + 1, busX), trackY, PRIMARY_BLUE));
            g2.drawLine(padX, trackY, busX, trackY);

            // Draw dashed remaining highlight to selected destination
            if (destination != null && !bus.hasPassedStop(destination)) {
                int destX = padX + (int) Math.round((destination.getDistanceFromStartKm() / totalKm) * trackW);
                if (destX > busX + 4) {
                    Stroke old = g2.getStroke();
                    g2.setStroke(new BasicStroke(2.2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND,
                            0f, new float[]{6f, 5f}, 0f));
                    g2.setColor(new Color(21, 128, 61, 170));
                    g2.drawLine(busX, trackY - 11, destX, trackY - 11);
                    g2.setStroke(old);
                }
            }

            // Draw stop nodes and labels
            List<BusStop> stops = route.getStops();
            for (int i = 0; i < stops.size(); i++) {
                BusStop stop = stops.get(i);
                double ratio = (totalKm > 0) ? stop.getDistanceFromStartKm() / totalKm : 0;
                int sx = padX + (int) Math.round(ratio * trackW);
                boolean passed = bus.getCurrentPositionKm() + 0.01 >= stop.getDistanceFromStartKm();
                boolean isDest = destination != null && destination.getName().equalsIgnoreCase(stop.getName());

                if (isDest) {
                    g2.setColor(new Color(21, 128, 61, 45));
                    g2.fillOval(sx - 13, trackY - 13, 26, 26);
                }

                g2.setColor(isDest ? GREEN : (passed ? PRIMARY_BLUE : Color.WHITE));
                g2.fillOval(sx - 8, trackY - 8, 16, 16);

                g2.setColor(isDest ? GREEN : PRIMARY_BLUE);
                g2.setStroke(new BasicStroke(2.2f));
                g2.drawOval(sx - 8, trackY - 8, 16, 16);

                if (passed && !isDest) {
                    g2.setColor(Color.WHITE);
                    g2.fillOval(sx - 3, trackY - 3, 6, 6);
                }

                // Stop Name (below track)
                g2.setFont(new Font(FONT_FAMILY, Font.BOLD, 11));
                g2.setColor(isDest ? GREEN : NAVY_DARK);
                String name = stop.getName();
                if (name.length() > 16) {
                    // Wrap long names cleanly near the middle space
                    int split = name.lastIndexOf(' ');
                    if (split > 0) {
                        String l1 = name.substring(0, split);
                        String l2 = name.substring(split + 1);
                        FontMetrics fm = g2.getFontMetrics();
                        g2.drawString(l1, clampTextX(sx - fm.stringWidth(l1) / 2, fm.stringWidth(l1)), trackY + 26);
                        g2.drawString(l2, clampTextX(sx - fm.stringWidth(l2) / 2, fm.stringWidth(l2)), trackY + 39);
                    } else {
                        FontMetrics fm = g2.getFontMetrics();
                        g2.drawString(name, clampTextX(sx - fm.stringWidth(name) / 2, fm.stringWidth(name)), trackY + 26);
                    }
                } else {
                    FontMetrics fm = g2.getFontMetrics();
                    g2.drawString(name, clampTextX(sx - fm.stringWidth(name) / 2, fm.stringWidth(name)), trackY + 26);
                }

                // Distance marker (above track or below wrapped name)
                g2.setFont(new Font(FONT_FAMILY, Font.PLAIN, 10));
                g2.setColor(TEXT_MUTED);
                String kmStr = String.format("%.1f km", stop.getDistanceFromStartKm());
                FontMetrics fkm = g2.getFontMetrics();
                int kmY = name.length() > 16 ? trackY + 53 : trackY + 41;
                g2.drawString(kmStr, clampTextX(sx - fkm.stringWidth(kmStr) / 2, fkm.stringWidth(kmStr)), kmY);

                if (isDest) {
                    g2.setFont(new Font(FONT_FAMILY, Font.BOLD, 9));
                    g2.setColor(GREEN);
                    String dTag = "DEST";
                    FontMetrics fd = g2.getFontMetrics();
                    g2.drawString(dTag, sx - fd.stringWidth(dTag) / 2, trackY - 18);
                }
            }

            // Draw animated Bus Marker Pill
            int markerW = 36;
            int markerH = 26;
            int mx = busX - markerW / 2;
            int my = trackY - 38;

            // Little pointer triangle
            g2.setColor(NAVY_DARK);
            int[] tx = {busX - 5, busX + 5, busX};
            int[] ty = {my + markerH - 1, my + markerH - 1, trackY - 9};
            g2.fillPolygon(tx, ty, 3);

            g2.fillRoundRect(mx, my, markerW, markerH, 9, 9);
            g2.setColor(SKY_ACCENT);
            g2.setStroke(new BasicStroke(1.5f));
            g2.drawRoundRect(mx, my, markerW, markerH, 9, 9);
            paintBusGlyph(g2, mx + 7, my + 5, 22, 17, Color.WHITE);

            // Top-left live km readout
            g2.setFont(new Font(FONT_FAMILY, Font.BOLD, 10));
            g2.setColor(ROYAL_BLUE);
            g2.drawString(String.format("Simulated Distance Covered: %.2f / %.1f km  (%.0f%%)",
                    bus.getCurrentPositionKm(), totalKm, bus.getProgressPercent()), 14, 18);

            g2.dispose();
        }

        private int clampTextX(int x, int textW) {
            return Math.max(6, Math.min(getWidth() - textW - 6, x));
        }
    }

    /**
     * Compact horizontal bar chart comparing ETA across Low / Moderate / Heavy traffic.
     */
    private static class TrafficComparisonPanel extends JPanel {
        private double remainingKm = 0;
        private double baseSpeed = 40;
        private ArrivalPredictor.TrafficCondition active = ArrivalPredictor.TrafficCondition.MODERATE;
        private ArrivalPredictor predictor;

        TrafficComparisonPanel() {
            setOpaque(false);
        }

        void updateData(double remainingKm, double baseSpeed,
                        ArrivalPredictor.TrafficCondition active, ArrivalPredictor predictor) {
            this.remainingKm = remainingKm;
            this.baseSpeed = baseSpeed;
            this.active = active;
            this.predictor = predictor;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (predictor == null) {
                return;
            }
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            g2.setColor(new Color(248, 250, 252));
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
            g2.setColor(CARD_BORDER);
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);

            g2.setFont(new Font(FONT_FAMILY, Font.BOLD, 10));
            g2.setColor(TEXT_MUTED);
            g2.drawString("TRAFFIC IMPACT COMPARISON  (SAME REMAINING DISTANCE)", 12, 18);

            ArrivalPredictor.TrafficCondition[] conds = ArrivalPredictor.TrafficCondition.values();
            double[] etas = new double[conds.length];
            double maxEta = 1.0;
            for (int i = 0; i < conds.length; i++) {
                double spd = predictor.calculateEstimatedSpeed(baseSpeed, conds[i]);
                etas[i] = remainingKm <= 0.01 ? 0.0 : predictor.calculateEtaMinutes(remainingKm, spd);
                if (etas[i] > maxEta) {
                    maxEta = etas[i];
                }
            }

            Color[] colors = {GREEN, AMBER, RED};
            int labelW = 92;
            int valueW = 96;
            int barStartX = 12 + labelW;
            int maxBarW = Math.max(80, getWidth() - barStartX - valueW - 14);

            int rowY = 36;
            for (int i = 0; i < conds.length; i++) {
                boolean isSelected = (conds[i] == active);
                g2.setFont(new Font(FONT_FAMILY, isSelected ? Font.BOLD : Font.PLAIN, 11));
                g2.setColor(isSelected ? NAVY_DARK : TEXT_SECONDARY);
                g2.drawString(conds[i].getShortName(), 12, rowY);
                if (isSelected) {
                    int ax = 12 + g2.getFontMetrics().stringWidth(conds[i].getShortName()) + 6;
                    g2.setColor(colors[i]);
                    g2.fillOval(ax, rowY - 7, 6, 6);
                }

                // Bar background
                g2.setColor(new Color(226, 232, 240));
                g2.fillRoundRect(barStartX, rowY - 9, maxBarW, 10, 8, 8);

                // Bar fill
                int fillW = remainingKm <= 0.01 ? 4 : Math.max(8, (int) Math.round((etas[i] / maxEta) * maxBarW));
                g2.setColor(isSelected ? colors[i] : new Color(colors[i].getRed(), colors[i].getGreen(), colors[i].getBlue(), 120));
                g2.fillRoundRect(barStartX, rowY - 9, fillW, 10, 8, 8);

                // ETA text
                double spd = predictor.calculateEstimatedSpeed(baseSpeed, conds[i]);
                String val = String.format("%.1f min (%.0f km/h)", etas[i], spd);
                g2.setFont(new Font(FONT_FAMILY, isSelected ? Font.BOLD : Font.PLAIN, 10));
                g2.setColor(isSelected ? colors[i] : TEXT_MUTED);
                g2.drawString(val, barStartX + maxBarW + 10, rowY);

                rowY += 18;
            }
            g2.dispose();
        }
    }
}
