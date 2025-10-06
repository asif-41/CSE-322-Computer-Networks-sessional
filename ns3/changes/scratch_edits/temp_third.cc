/* -*- Mode:C++; c-file-style:"gnu"; indent-tabs-mode:nil; -*- */
/*
 * This program is free software; you can redistribute it and/or modify
 * it under the terms of the GNU General Public License version 2 as
 * published by the Free Software Foundation;
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program; if not, write to the Free Software
 * Foundation, Inc., 59 Temple Place, Suite 330, Boston, MA  02111-1307  USA
 */

#include <fstream>
#include "ns3/core-module.h"
#include "ns3/point-to-point-module.h"
#include "ns3/network-module.h"
#include "ns3/applications-module.h"
#include "ns3/mobility-module.h"
#include "ns3/csma-module.h"
#include "ns3/internet-module.h"
#include "ns3/yans-wifi-helper.h"
#include "ns3/ssid.h"




// Default Network Topology
//
//   Wifi 10.1.3.0
//                 AP
//  *    *    *    *
//  |    |    |    |    10.1.1.0
// n5   n6   n7   n0 -------------- n1   n2   n3   n4
//                   point-to-point  |    |    |    |
//                                   ================
//                                     LAN 10.1.2.0

using namespace ns3;



void parseIp(uint32_t ip){

    uint32_t a, b, c, d;

    d = ip % ( (uint32_t) pow(2, 8) );
    c = ip % ( (uint32_t) pow(2, 16) ) / ( (uint32_t) pow(2,8) );
    b = ip % ( (uint32_t) pow(2, 24) ) / ( (uint32_t) pow(2,16) );
    a = ip % ( (uint32_t) pow(2, 32) ) / ( (uint32_t) pow(2,24) );
    
    std::cout << a << "." << b << "."<< c << "."<< d << std::endl;
}

void showIpAddress(Ptr<Node> node){

    //  IP ADDRESS RETREIVE
    Ptr<Ipv4> ipv4 = node->GetObject<Ipv4> ();

    int cnt = ipv4->GetNInterfaces();
    for(int i=1; i<cnt; i++){
        Ipv4InterfaceAddress addr = ipv4->GetAddress(i, 0);
        Ipv4Address ipAddr = addr.GetLocal();
        parseIp(ipAddr.Get());
    }
}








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










NS_LOG_COMPONENT_DEFINE ("ThirdScriptExample");

int 
main (int argc, char *argv[])
{
  bool verbose = true;
  uint32_t nCsma = 3;
  uint32_t nWifi = 3;
  bool tracing = true;
  std::string tcpVariant = "TcpNewReno"; 
  uint32_t payloadSize = 1024;

  CommandLine cmd (__FILE__);
  cmd.AddValue ("nCsma", "Number of \"extra\" CSMA nodes/devices", nCsma);
  cmd.AddValue ("nWifi", "Number of wifi STA devices", nWifi);
  cmd.AddValue ("verbose", "Tell echo applications to log if true", verbose);
  cmd.AddValue ("tracing", "Enable pcap tracing", tracing);
  cmd.Parse (argc,argv);

  // The underlying restriction of 18 is due to the grid position
  // allocator's configuration; the grid layout will exceed the
  // bounding box if more than 18 nodes are provided.
  if (nWifi > 18)
    {
      std::cout << "nWifi should be 18 or less; otherwise grid layout exceeds the bounding box" << std::endl;
      return 1;
    }

  if (verbose)
    {
      LogComponentEnable ("UdpEchoClientApplication", LOG_LEVEL_INFO);
      LogComponentEnable ("UdpEchoServerApplication", LOG_LEVEL_INFO);
    }
  

  tcpVariant = std::string ("ns3::") + tcpVariant;

  // Select TCP variant
  if (tcpVariant.compare ("ns3::TcpWestwoodPlus") == 0)
    {
      // TcpWestwoodPlus is not an actual TypeId name; we need TcpWestwood here
      Config::SetDefault ("ns3::TcpL4Protocol::SocketType", TypeIdValue (TcpWestwood::GetTypeId ()));
      // the default protocol type in ns3::TcpWestwood is WESTWOOD
      Config::SetDefault ("ns3::TcpWestwood::ProtocolType", EnumValue (TcpWestwood::WESTWOODPLUS));
    }
  else
    {
      TypeId tcpTid;
      NS_ABORT_MSG_UNLESS (TypeId::LookupByNameFailSafe (tcpVariant, &tcpTid), "TypeId " << tcpVariant << " not found");
      Config::SetDefault ("ns3::TcpL4Protocol::SocketType", TypeIdValue (TypeId::LookupByName (tcpVariant)));
    }
 
  /* Configure TCP Options */
  Config::SetDefault ("ns3::TcpSocket::SegmentSize", UintegerValue (payloadSize));


  NodeContainer p2pNodes;
  p2pNodes.Create (2);

  PointToPointHelper pointToPoint;
  pointToPoint.SetDeviceAttribute ("DataRate", StringValue ("10Mbps"));
  pointToPoint.SetChannelAttribute ("Delay", StringValue ("2ms"));

  NetDeviceContainer p2pDevices;
  p2pDevices = pointToPoint.Install (p2pNodes);

  NodeContainer csmaNodes;
  csmaNodes.Add (p2pNodes.Get (1));
  csmaNodes.Create (nCsma);

  CsmaHelper csma;
  csma.SetChannelAttribute ("DataRate", StringValue ("100Mbps"));
  csma.SetChannelAttribute ("Delay", TimeValue (NanoSeconds (6560)));

  NetDeviceContainer csmaDevices;
  csmaDevices = csma.Install (csmaNodes);

  NodeContainer wifiStaNodes;
  wifiStaNodes.Create (nWifi);
  NodeContainer wifiApNode = p2pNodes.Get (0);

  YansWifiChannelHelper channel = YansWifiChannelHelper::Default ();
  YansWifiPhyHelper phy;
  phy.SetChannel (channel.Create ());

  WifiHelper wifi;
  wifi.SetRemoteStationManager ("ns3::AarfWifiManager");

  WifiMacHelper mac;
  Ssid ssid = Ssid ("ns-3-ssid");
  mac.SetType ("ns3::StaWifiMac",
               "Ssid", SsidValue (ssid),
               "ActiveProbing", BooleanValue (false));

  NetDeviceContainer staDevices;
  staDevices = wifi.Install (phy, mac, wifiStaNodes);

  mac.SetType ("ns3::ApWifiMac",
               "Ssid", SsidValue (ssid));

  NetDeviceContainer apDevices;
  apDevices = wifi.Install (phy, mac, wifiApNode);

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
  mobility.Install (wifiStaNodes);

  mobility.SetMobilityModel ("ns3::ConstantPositionMobilityModel");
  mobility.Install (wifiApNode);

  InternetStackHelper stack;
  stack.Install (csmaNodes);
  stack.Install (wifiApNode);
  stack.Install (wifiStaNodes);

  Ipv4AddressHelper address;

  address.SetBase ("10.1.1.0", "255.255.255.0");
  Ipv4InterfaceContainer p2pInterfaces;
  p2pInterfaces = address.Assign (p2pDevices);

  address.SetBase ("10.1.2.0", "255.255.255.0");
  Ipv4InterfaceContainer csmaInterfaces;
  csmaInterfaces = address.Assign (csmaDevices);

  address.SetBase ("10.1.3.0", "255.255.255.0");
  Ipv4InterfaceContainer wifiStaNodesInterfaces, wifiApNodeInterfaces;
  wifiStaNodesInterfaces = address.Assign (staDevices);
  wifiApNodeInterfaces = address.Assign (apDevices);
  
  Ipv4GlobalRoutingHelper::PopulateRoutingTables ();






    
    /*
    uint16_t sinkPort = 8080;
    Address sinkAddress (InetSocketAddress (wifiStaNodesInterfaces.GetAddress (nWifi-1), sinkPort));
    PacketSinkHelper packetSinkHelper ("ns3::TcpSocketFactory", InetSocketAddress (Ipv4Address::GetAny (), sinkPort));
    ApplicationContainer sinkApps = packetSinkHelper.Install (wifiStaNodes.Get(nWifi-1));
    sinkApps.Start (Seconds (0.1));
    sinkApps.Stop (Seconds (20.));



    Ptr<Socket> ns3TcpSocket = Socket::CreateSocket (csmaNodes.Get (nCsma), TcpSocketFactory::GetTypeId ());
    Ptr<MyApp> app = CreateObject<MyApp> ();
    app->Setup (ns3TcpSocket, sinkAddress, payloadSize, 5, DataRate ("5Mbps"));
    csmaNodes.Get (nCsma)->AddApplication (app);
    app->SetStartTime (Seconds (1.0));
    app->SetStopTime (Seconds (20.0));

    */

    


    
    //  2 wifi node for transmission
    //  1 wifi node for receive-transmission
    //  1 csma node for receive-transmission

    uint16_t sinkPort = 8080;
    PacketSinkHelper packetSinkHelper ("ns3::TcpSocketFactory", InetSocketAddress (Ipv4Address::GetAny (), sinkPort));

    ApplicationContainer sinkApps;
    sinkApps.Add(packetSinkHelper.Install(wifiStaNodes.Get(0)));
    sinkApps.Add(packetSinkHelper.Install(wifiStaNodes.Get(1)));
    sinkApps.Add(packetSinkHelper.Install(wifiStaNodes.Get(2)));
    sinkApps.Add(packetSinkHelper.Install(csmaNodes.Get(nCsma)));
    sinkApps.Start (Seconds (0.1));
    sinkApps.Stop (Seconds (20.0));



    Ptr<Socket> ns3TcpSocket1 = Socket::CreateSocket (wifiStaNodes.Get (0), TcpSocketFactory::GetTypeId ());
    Address sinkAddress1 (InetSocketAddress (csmaInterfaces.GetAddress (nCsma), sinkPort));
    Ptr<MyApp> app1 = CreateObject<MyApp> ();
    app1->Setup (ns3TcpSocket1, sinkAddress1, payloadSize, 1000, DataRate ("5Mbps"));
    wifiStaNodes.Get (0)->AddApplication (app1);
    app1->SetStartTime (Seconds (1.0));
    app1->SetStopTime (Seconds (20.0));


    Ptr<Socket> ns3TcpSocket2 = Socket::CreateSocket (wifiStaNodes.Get (1), TcpSocketFactory::GetTypeId ());
    Address sinkAddress2 (InetSocketAddress (csmaInterfaces.GetAddress (nCsma), sinkPort));
    Ptr<MyApp> app2 = CreateObject<MyApp> ();
    app2->Setup (ns3TcpSocket2, sinkAddress2, payloadSize, 1000, DataRate ("5Mbps"));
    wifiStaNodes.Get (1)->AddApplication (app2);
    app2->SetStartTime (Seconds (1.0));
    app2->SetStopTime (Seconds (20.0));


    for(uint32_t i=0; i<nWifi; i++){
        Ptr<Socket> ns3TcpSocket = Socket::CreateSocket (csmaNodes.Get(nCsma), TcpSocketFactory::GetTypeId ());
        Address sinkAddress (InetSocketAddress (wifiStaNodesInterfaces.GetAddress (i), sinkPort));
        Ptr<MyApp> app = CreateObject<MyApp> ();
        app->Setup (ns3TcpSocket, sinkAddress, payloadSize, 1000, DataRate ("5Mbps"));
        csmaNodes.Get (nCsma)->AddApplication (app);
        app->SetStartTime (Seconds (1.0));
        app->SetStopTime (Seconds (20.0));
    }
    

    /*
    
    for(uint32_t i=0; i<csmaNodes.GetN(); i++){
        std::cout << "CSMA " << i << " id: " << csmaNodes.Get(i)->GetId() << std::endl;
        showIpAddress(csmaNodes.Get(i));
        std::cout << std::endl;
    }
    
    for(uint32_t i=0; i<wifiStaNodes.GetN(); i++){
        std::cout << "WIFI STA NODES " << i << " id: " << wifiStaNodes.Get(i)->GetId() << std::endl;
        showIpAddress(wifiStaNodes.Get(i));
        std::cout << std::endl;
    }

    std::cout << "WIFI AP NODE " << " id: " << wifiApNode.Get(0)->GetId() << std::endl;
    showIpAddress(wifiApNode.Get(0));
    std::cout << std::endl;

    */
    



  Simulator::Stop (Seconds (5.0));

  //Generating trace file
  AsciiTraceHelper asciiTraceHelper;
  pointToPoint.EnableAsciiAll(asciiTraceHelper.CreateFileStream("./output/temp_pointToPoint.tr"));
  csma.EnableAsciiAll(asciiTraceHelper.CreateFileStream("./output/temp_csma.tr"));
  phy.EnableAsciiAll(asciiTraceHelper.CreateFileStream("./output/temp_phy.tr"));

  phy.EnablePcapAll("./output/temp_phy.pcap");

  Simulator::Run ();
  Simulator::Destroy ();
  return 0;
}