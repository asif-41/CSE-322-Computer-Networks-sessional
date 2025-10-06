
#include <stdio.h>
#include <stdlib.h>
#include<time.h>
#include <fstream>
#include "ns3/core-module.h"
#include "ns3/network-module.h"
#include "ns3/internet-module.h"
#include "ns3/point-to-point-module.h"
#include "ns3/applications-module.h"

#include "ns3/stats-module.h"
#include "ns3/yans-wifi-helper.h"
#include "ns3/ssid.h"
#include "ns3/mobility-module.h"
#include "ns3/callback.h"


using namespace ns3;

NS_LOG_COMPONENT_DEFINE ("SixthScriptExample");

int recieveCount = 0;

// ===========================================================================
//
//         node 0                 node 1
//   +----------------+    +----------------+
//   |    ns-3 TCP    |    |    ns-3 TCP    |
//   +----------------+    +----------------+
//   |    10.1.1.1    |    |    10.1.1.2    |
//   +----------------+    +----------------+
//   | point-to-point |    | point-to-point |
//   +----------------+    +----------------+
//           |                     |
//           +---------------------+
//                5 Mbps, 2 ms
//
//
// We want to look at changes in the ns-3 TCP congestion window.  We need
// to crank up a flow and hook the CongestionWindow attribute on the socket
// of the sender.  Normally one would use an on-off application to generate a
// flow, but this has a couple of problems.  First, the socket of the on-off
// application is not created until Application Start time, so we wouldn't be
// able to hook the socket (now) at configuration time.  Second, even if we
// could arrange a call after start time, the socket is not public so we
// couldn't get at it.
//
// So, we can cook up a simple version of the on-off application that does what
// we want.  On the plus side we don't need all of the complexity of the on-off
// application.  On the minus side, we don't have a helper, so we have to get
// a little more involved in the details, but this is trivial.
//
// So first, we create a socket and do the trace connect on it; then we pass
// this socket into the constructor of our simple application which we then
// install in the source node.
// ===========================================================================
//
class MyApp : public Application
{
public:
  MyApp ();
  virtual ~MyApp ();

  /**
   * Register this type.
   * \return The TypeId.
   */
  static TypeId GetTypeId (void);
  void Setup (Ptr<Socket> socket, Address address, uint32_t packetSize, uint32_t nPackets, DataRate dataRate);

private:
  virtual void StartApplication (void);
  virtual void StopApplication (void);

  void ScheduleTx (void);
  void SendPacket (void);

  Ptr<Socket>     m_socket;
  Address         m_peer;
  uint32_t        m_packetSize;
  uint32_t        m_nPackets;
  DataRate        m_dataRate;
  EventId         m_sendEvent;
  bool            m_running;
  uint32_t        m_packetsSent;
};

MyApp::MyApp ()
  : m_socket (0),
    m_peer (),
    m_packetSize (0),
    m_nPackets (0),
    m_dataRate (0),
    m_sendEvent (),
    m_running (false),
    m_packetsSent (0)
{
}

MyApp::~MyApp ()
{
  m_socket = 0;
}

/* static */
TypeId MyApp::GetTypeId (void)
{
  static TypeId tid = TypeId ("MyApp")
    .SetParent<Application> ()
    .SetGroupName ("Tutorial")
    .AddConstructor<MyApp> ()
    ;
  return tid;
}

void
MyApp::Setup (Ptr<Socket> socket, Address address, uint32_t packetSize, uint32_t nPackets, DataRate dataRate)
{
  m_socket = socket;
  m_peer = address;
  m_packetSize = packetSize;
  m_nPackets = nPackets;
  m_dataRate = dataRate;
}

void
MyApp::StartApplication (void)
{
  m_running = true;
  m_packetsSent = 0;
  m_socket->Bind ();
  m_socket->Connect (m_peer);
  SendPacket ();
}

void
MyApp::StopApplication (void)
{
  m_running = false;

  if (m_sendEvent.IsRunning ())
    {
      Simulator::Cancel (m_sendEvent);
    }

  if (m_socket)
    {
      m_socket->Close ();
    }
}

void
MyApp::SendPacket (void)
{
  Ptr<Packet> packet = Create<Packet> (m_packetSize);
  m_socket->Send (packet);

  if (++m_packetsSent < m_nPackets)
    {
      ScheduleTx ();
    }
}

void
MyApp::ScheduleTx (void)
{
  if (m_running)
    {
      Time tNext (Seconds (m_packetSize * 8 / static_cast<double> (m_dataRate.GetBitRate ())));
      m_sendEvent = Simulator::Schedule (tNext, &MyApp::SendPacket, this);
    }
}

static void
CwndChange (Ptr<OutputStreamWrapper> stream, uint32_t oldCwnd, uint32_t newCwnd)
{
  // NS_LOG_UNCOND (Simulator::Now ().GetSeconds () << "\t" << newCwnd);
  // std::cout<<Simulator::Now ().GetSeconds () << "\t" << oldCwnd << "\t" << newCwnd << std::endl;
  *stream->GetStream () << Simulator::Now ().GetSeconds () << " " << oldCwnd << " " << newCwnd << std::endl;
}



int main(){
    uint32_t payloadSize = 1472;
    std::string tcpVariant = "ns3::TcpNewReno";
    int nWifi = 7;
    int nFlows = 6;
    int nPackets = 50000;
    std::string senderDataRate = "100Mbps";
    std::string bottleNeckDataRate = "5Mbps";
    std::string bottleNeckDelay = "2ms";
    int simulationTimeInSeconds = 5;

    srand(time(0));

    Config::SetDefault ("ns3::TcpL4Protocol::SocketType", StringValue (tcpVariant));
    Config::SetDefault ("ns3::TcpSocket::SegmentSize", UintegerValue (payloadSize));

    // setup routers
    NodeContainer p2pNode;
    p2pNode.Create(2);

    PointToPointHelper pointToPoint;
    pointToPoint.SetDeviceAttribute ("DataRate", StringValue (bottleNeckDataRate));
    pointToPoint.SetChannelAttribute ("Delay", StringValue (bottleNeckDelay));

    NetDeviceContainer pointToPointDevies;
    pointToPointDevies = pointToPoint.Install(p2pNode);


    // setup sender devices
    NodeContainer senderWifiStaNodes;
    senderWifiStaNodes.Create(nWifi);
    NodeContainer senderWifiApNode = p2pNode.Get(0);

    YansWifiChannelHelper channel = YansWifiChannelHelper::Default ();
    YansWifiPhyHelper phy;
    phy.SetChannel (channel.Create ());

    WifiHelper senderWifi;
    senderWifi.SetRemoteStationManager ("ns3::AarfWifiManager");

    WifiMacHelper mac;
    Ssid ssid = Ssid ("ns-3-ssid");
    mac.SetType ("ns3::StaWifiMac",
                "Ssid", SsidValue (ssid),
                "ActiveProbing", BooleanValue (false));

    NetDeviceContainer senderStaDevices;
    senderStaDevices = senderWifi.Install (phy, mac, senderWifiStaNodes);

    mac.SetType ("ns3::ApWifiMac",
               "Ssid", SsidValue (ssid));

    NetDeviceContainer senderApDevices;
    senderApDevices = senderWifi.Install (phy, mac, senderWifiApNode);

    
    
    //setup reciever devices
    NodeContainer recieverWifiStaNodes;
    recieverWifiStaNodes.Create(nWifi);
    NodeContainer recieverWifiApNode = p2pNode.Get(1);

    YansWifiChannelHelper channel2 = YansWifiChannelHelper::Default ();
    YansWifiPhyHelper phy2;
    phy2.SetChannel (channel2.Create ());

    WifiHelper recieverWifi;
    recieverWifi.SetRemoteStationManager ("ns3::AarfWifiManager");

    WifiMacHelper mac2;
    Ssid ssid2 = Ssid ("ns-3-ssid");
    mac2.SetType ("ns3::StaWifiMac",
                "Ssid", SsidValue (ssid2),
                "ActiveProbing", BooleanValue (false));
    
    NetDeviceContainer recieverStaDevices;
    recieverStaDevices = recieverWifi.Install (phy2, mac2, recieverWifiStaNodes);

    mac2.SetType ("ns3::ApWifiMac",
               "Ssid", SsidValue (ssid2));

    NetDeviceContainer recieverApDevices;
    recieverApDevices = recieverWifi.Install (phy2, mac2, recieverWifiApNode);


    //setup mobility model
    MobilityHelper mobility;

    mobility.SetPositionAllocator ("ns3::GridPositionAllocator",
                                    "MinX", DoubleValue (0.0),
                                    "MinY", DoubleValue (0.0),
                                    "DeltaX", DoubleValue (5.0),
                                    "DeltaY", DoubleValue (10.0),
                                    "GridWidth", UintegerValue (3),
                                    "LayoutType", StringValue ("RowFirst"));

    mobility.SetMobilityModel ("ns3::RandomWalk2dMobilityModel",
                                "Bounds", RectangleValue (Rectangle (-50, 50, -50, 50)));
    mobility.Install (senderWifiStaNodes);
    mobility.Install(recieverWifiStaNodes);

    mobility.SetMobilityModel ("ns3::ConstantPositionMobilityModel");
    mobility.Install(senderWifiApNode);
    mobility.Install(recieverWifiApNode);


    // setup internet stack
    InternetStackHelper stack;
    stack.InstallAll();

    // setup address
    Ipv4AddressHelper address;
    Ipv4InterfaceContainer p2pInterfaces, recieverWifiInterfaces, senderWifiInterfaces;

    address.SetBase ("10.1.1.0", "255.255.255.0");
    p2pInterfaces = address.Assign (pointToPointDevies);


    address.SetBase ("10.1.2.0", "255.255.255.0");
    Ipv4InterfaceContainer senderStaInterfaces = address.Assign (senderStaDevices);
    // senderWifiInterfaces.Add(sifc1);
    Ipv4InterfaceContainer senderApInterface=address.Assign (senderApDevices);
    // senderWifiInterfaces.Add(sifc2);


    address.SetBase ("10.1.3.0", "255.255.255.0");
    Ipv4InterfaceContainer recieverStaInterfaces = address.Assign (recieverStaDevices);
    // recieverWifiInterfaces.Add(rifc1);
    Ipv4InterfaceContainer recieverApInterface = address.Assign (recieverApDevices);
    // recieverWifiInterfaces.Add(rifc2);

    Ipv4GlobalRoutingHelper::PopulateRoutingTables ();


    uint16_t sp = 8080;
    for(int i=0;i<nFlows; i++){

      // int recieverNodeNo = rand()%nWifi;
      // int sp = 8080 + i;

      Address sinkAddress (InetSocketAddress (recieverStaInterfaces.GetAddress(nWifi-1-i), sp));
      PacketSinkHelper packetSinkHelper ("ns3::TcpSocketFactory", InetSocketAddress (Ipv4Address::GetAny(), sp));
      ApplicationContainer sinkApps = packetSinkHelper.Install (recieverWifiStaNodes.Get (nWifi-1-i));
      sinkApps.Start (Seconds (0));
      sinkApps.Stop (Seconds (simulationTimeInSeconds));

      Ptr<Socket> ns3TcpSocket = Socket::CreateSocket (senderWifiStaNodes.Get (nWifi-1-i), TcpSocketFactory::GetTypeId ());
      Ptr<MyApp> app = CreateObject<MyApp> ();
      app->Setup (ns3TcpSocket, sinkAddress, payloadSize, nPackets, DataRate (senderDataRate));
      senderWifiStaNodes.Get (nWifi-1-i)->AddApplication (app);
      app->SetStartTime (Seconds (1));
      app->SetStopTime (Seconds (simulationTimeInSeconds));

      std::ostringstream oss;
      oss << "./output/flow" << i+1 <<  ".cwnd";
      AsciiTraceHelper asciiTraceHelper;
      Ptr<OutputStreamWrapper> stream = asciiTraceHelper.CreateFileStream (oss.str());
      ns3TcpSocket->TraceConnectWithoutContext ("CongestionWindow", MakeBoundCallback (&CwndChange, stream));
    }
    
    

    // uint16_t sinkPort = 8080;
    // Address sinkAddress (InetSocketAddress (recieverStaInterfaces.GetAddress(0), sinkPort));
    // PacketSinkHelper packetSinkHelper ("ns3::TcpSocketFactory", InetSocketAddress (Ipv4Address::GetAny(), sinkPort));
    // ApplicationContainer sinkApps = packetSinkHelper.Install (recieverWifiStaNodes.Get (0));
    // sinkApps.Start (Seconds (0));
    // sinkApps.Stop (Seconds (120));

    // Ptr<Socket> ns3TcpSocket = Socket::CreateSocket (p2pNode.Get (0), TcpSocketFactory::GetTypeId ());
    // Ptr<MyApp> app = CreateObject<MyApp> ();
    // app->Setup (ns3TcpSocket, sinkAddress, payloadSize, nPackets, DataRate ("100Mbps"));
    // p2pNode.Get (0)->AddApplication (app);
    // app->SetStartTime (Seconds (1));
    // app->SetStopTime (Seconds (20));

    // Ptr<Node> nd = senderWifiStaNodes.Get(0);
    // NS_LOG_UNCOND(nd->GetId());
    
    // AsciiTraceHelper asciiTraceHelper;
    // Ptr<OutputStreamWrapper> stream = asciiTraceHelper.CreateFileStream ("./output/offline3.cwnd");
    // ns3TcpSocket->TraceConnectWithoutContext ("CongestionWindow", MakeBoundCallback (&CwndChange, stream));

    Simulator::Stop (Seconds (simulationTimeInSeconds));
    Simulator::Run ();
    Simulator::Destroy ();

    return 0;
}