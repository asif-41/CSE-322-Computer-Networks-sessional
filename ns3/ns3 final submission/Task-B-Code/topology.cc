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

#include "ns3/core-module.h"
#include "ns3/network-module.h"
#include "ns3/csma-module.h"
#include "ns3/internet-module.h"
#include "ns3/point-to-point-module.h"
#include "ns3/applications-module.h"
#include "ns3/ipv4-global-routing-helper.h"
#include "ns3/bridge-module.h"

using namespace ns3;
NS_LOG_COMPONENT_DEFINE ("offline");


//                                     Default Network Topology 
//  
//                                                                    10.0.2.0                                                          |                                                            
//                                                                                                                                      |
//                                                                     n6   n7                                                          |
//                                                                      \   /                                                           |
//                                                                       \ /                                                            |
//                                                                       n18                                  10.0.3.0                  |
//  n2               n3                                                   |                                     ____________n8          |
//    \____________  |                                                    |                                    /                        |
//                 \ |                   L1                   L2          |           L3                      /                         |
//  n1 ------------ n16 ----- n12 ---------------- n13 ----------------- n14 ------------------ n15 ------- n19 ----------- n9          |
//                   |               10.0.4.0       |        10.0.5.0              10.0.6.0                  |  \                       |
//  n0_______________|                              |                                                        |   \____________n10       |
//                                                 n17                                                       |                          |
//               10.0.0.0                          /  \                                                      |________________n11       |
//                                                /    \                                                                                |
//                                               n4    n5                                                                               |
//                                                                                                                                      |
//                                                10.0.1.0                                                                              |
//   n16 - n19 -> bridges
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





uint64_t rec = 0;
double_t min_time = 100;
double_t max_time = -1;

static void
CwndChange (uint32_t oldCwnd, uint32_t newCwnd)
{
  
  std::cout << "Cwnd at " << Simulator::Now ().GetSeconds () << "\t" << oldCwnd << "\t" << newCwnd << std::endl;
}

static void
RxDrop (std::string context, Ptr<const Packet> p)
{
  std::cout << context << std::endl;
  std::cout << "Drop at " << Simulator::Now ().GetSeconds () << "\t" << p->GetSerializedSize() << std::endl;
}

void RxTrace(std::string context, Ptr< const Packet > packet){
  
  //std::cout << "Receive at " << Simulator::Now ().GetSeconds () << "\t" << packet->GetSize() << std::endl;
  
  rec += packet->GetSize();
  min_time = std::min(Simulator::Now().GetSeconds(), min_time);
  max_time = std::max(Simulator::Now().GetSeconds(), max_time);
}







/**
 * @brief 
 * 
 * @param receiver receiver node
 * @param rec_interface pair of Ipv4, interface_index
 * @param sender sender node
 * @param port receiver port
 * @param packet_size each packet size
 * @param packet_count total packet count to send
 * @param data_rate data rate
 * @param rec_start_sec listener start time
 * @param start_sec flow start time
 * @param end_sec flow end time
 */

void makeFlow(Node &receiver, std::pair<ns3::Ptr<ns3::Ipv4>, uint32_t> rec_interface, Node &sender, uint32_t port,
                  uint32_t packet_size, uint32_t packet_count, DataRate data_rate,
                  uint32_t rec_start_sec, uint32_t start_sec, uint32_t end_sec){

  Ptr<Ipv4> receiver_ips = rec_interface.first;
  uint32_t ip_index = rec_interface.second;
  Ptr<Ipv4Interface> interface =  receiver_ips->GetObject<Ipv4L3Protocol> ()->GetInterface (ip_index);
 
  Address sinkAddress (InetSocketAddress ( interface->GetAddress(0).GetAddress(), port) );
  PacketSinkHelper packetSinkHelper ("ns3::TcpSocketFactory", InetSocketAddress (Ipv4Address::GetAny (), port));
  ApplicationContainer sinkApps = packetSinkHelper.Install ( &receiver);
  sinkApps.Start (Seconds (rec_start_sec));
  sinkApps.Stop (Seconds (end_sec));

  Ptr<Socket> ns3TcpSocket = Socket::CreateSocket ( &sender, TcpSocketFactory::GetTypeId ());

  Ptr<MyApp> app = CreateObject<MyApp> ();
  app->Setup (ns3TcpSocket, sinkAddress, packet_size, packet_count, data_rate);
  sender.AddApplication (app);
  app->SetStartTime (Seconds (start_sec));
  app->SetStopTime (Seconds (end_sec));


  ns3TcpSocket->TraceConnectWithoutContext ("CongestionWindow", MakeCallback (&CwndChange));
}





/**
 * @brief Create a Bridge Devices object
 * 
 * @param nodes node collection
 * @param bridge switch node
 * @param csma_helper csma channel creator
 * @param node_devices add devices to nodes
 * @param bridge_devices add devices to bridge devices
 */

void createBridgeDevices(NodeContainer &nodes, NodeContainer &bridge, CsmaHelper &csma_helper, 
                         NetDeviceContainer &bridge_devices, NetDeviceContainer &node_devices){

  for(uint32_t i=0; i<nodes.GetN(); i++){

    NetDeviceContainer bleh = csma_helper.Install( NodeContainer( nodes.Get(i), bridge.Get(0) ) );
    node_devices.Add(bleh.Get(0));
    bridge_devices.Add(bleh.Get(1));
  }
  BridgeHelper bridge_helper;
  bridge_helper.Install(bridge.Get(0), bridge_devices);
}


int 
main (int argc, char *argv[])
{
  uint32_t n_left = 4;
  uint32_t n_right = 4;
  uint32_t n_mid_left = 2;
  uint32_t n_mid_right = 2; 
  uint32_t n_router = 4;
  uint32_t n_bridge = 4;

  double_t buf_scale = 0.2;           //  buffer of each congested link = 0.2 * bandwidth-delay product
  std::string l1_rate = "400Mbps";
  std::string l3_rate = "500Mbps";
  std::string data_rate = "1000Mbps";
  std::string delay = "10ms";
  

  CommandLine cmd (__FILE__);
  cmd.AddValue ("Left", "Number of \"extra\" nodes in Left", n_left);
  cmd.AddValue ("Right", "Number of \"extra\" nodes in Right", n_right);
  cmd.AddValue ("Mid-Left", "Number of \"extra\" nodes in MidLeft", n_mid_left);
  cmd.AddValue ("Mid-Right", "Number of \"extra\" nodes in MidRight", n_mid_right);
  cmd.AddValue ("Buffer", "Scale link buffer as buffer*bandwidth*delay", buf_scale);
  cmd.Parse (argc,argv);


  /**
   * @brief Node buildup
   * 
   */

  NodeContainer left_nodes, right_nodes, mid_left_nodes, mid_right_nodes, router_nodes, bridge_nodes;
  left_nodes.Create(n_left);
  mid_left_nodes.Create(n_mid_left);
  mid_right_nodes.Create(n_mid_right);
  right_nodes.Create(n_right);
  router_nodes.Create(n_router);
  bridge_nodes.Create(n_bridge);



  /**
   * @brief Network devices buildup
   * 
   */




  /**
   * @brief Network devices for 
   *        Terminal nodes
   * 
   */

  CsmaHelper csma_helper;
  csma_helper.SetDeviceAttribute("Mtu", UintegerValue(65535));
  csma_helper.SetChannelAttribute("DataRate", StringValue(data_rate));
  csma_helper.SetChannelAttribute("Delay", StringValue(delay));

  NetDeviceContainer left_network_devices, mid_left_network_devices, mid_right_network_devices, right_network_devices;
  NetDeviceContainer bridgeDevices[n_bridge];
  

  //  Left Network
  NodeContainer bridge_node_0(bridge_nodes.Get(0));
  NodeContainer all_left_nodes(router_nodes.Get(0), left_nodes);

  createBridgeDevices(all_left_nodes, bridge_node_0, csma_helper, 
                      bridgeDevices[0], left_network_devices);
  

  //  Mid Left Network
  NodeContainer bridgeNode1(bridge_nodes.Get(1));
  NodeContainer all_mid_left_nodes(router_nodes.Get(1), mid_left_nodes);

  createBridgeDevices(all_mid_left_nodes, bridgeNode1, csma_helper, 
                      bridgeDevices[1], mid_left_network_devices);
  

  //  Right Left Network
  NodeContainer bridgeNode2(bridge_nodes.Get(2));
  NodeContainer all_mid_right_nodes(router_nodes.Get(2), mid_right_nodes);

  createBridgeDevices(all_mid_right_nodes, bridgeNode2, csma_helper, 
                      bridgeDevices[2], mid_right_network_devices);
  

  //  Left Network
  NodeContainer bridgeNode3(bridge_nodes.Get(3));
  NodeContainer all_right_nodes(router_nodes.Get(3), right_nodes);

  createBridgeDevices(all_right_nodes, bridgeNode3, csma_helper, 
                      bridgeDevices[3], right_network_devices);




  /**
   * @brief Network devices for
   *        Interneal routers
   * 
   */


  PointToPointHelper point_to_point;
  NetDeviceContainer l1_devices, l2_devices, l3_devices;


  //  Link 1

  point_to_point.SetDeviceAttribute ("DataRate", StringValue (l1_rate));
  point_to_point.SetChannelAttribute ("Delay", StringValue (delay));

  l1_devices = point_to_point.Install( NodeContainer(router_nodes.Get(0), router_nodes.Get(1) ));


  //  Link 2

  point_to_point.SetDeviceAttribute ("DataRate", StringValue (data_rate));
  point_to_point.SetChannelAttribute ("Delay", StringValue (delay));

  l2_devices = point_to_point.Install( NodeContainer(router_nodes.Get(1), router_nodes.Get(2) ));


  //  Link 3

  point_to_point.SetDeviceAttribute ("DataRate", StringValue (l3_rate));
  point_to_point.SetChannelAttribute ("Delay", StringValue (delay));

  l3_devices = point_to_point.Install( NodeContainer(router_nodes.Get(2), router_nodes.Get(3) ));





  /**
   * @brief Layers and ip assignments
   * 
   */


  InternetStackHelper stack;
  stack.Install(left_nodes);
  stack.Install(mid_left_nodes);
  stack.Install(mid_right_nodes);
  stack.Install(right_nodes);
  stack.Install(router_nodes);



  Ipv4AddressHelper address;
  Ipv4InterfaceContainer left_network_interfaces, mid_left_network_interfaces, mid_right_network_interfaces, right_network_interfaces;
  Ipv4InterfaceContainer l1_interfaces, l2_interfaces, l3_interfaces;

  address.SetBase ("10.0.0.0", "255.255.255.0");
  left_network_interfaces = address.Assign ( left_network_devices );

  address.SetBase ("10.0.1.0", "255.255.255.0");
  mid_left_network_interfaces = address.Assign ( mid_left_network_devices );

  address.SetBase ("10.0.2.0", "255.255.255.0");
  mid_right_network_interfaces = address.Assign ( mid_right_network_devices );

  address.SetBase ("10.0.3.0", "255.255.255.0");
  right_network_interfaces = address.Assign ( right_network_devices );

  address.SetBase ("10.0.4.0", "255.255.255.0");
  l1_interfaces = address.Assign ( l1_devices );

  address.SetBase ("10.0.5.0", "255.255.255.0");
  l2_interfaces = address.Assign ( l2_devices );

  address.SetBase ("10.0.6.0", "255.255.255.0");
  l3_interfaces = address.Assign ( l3_devices );

  



  /**
   * @brief Flows
   * 
   */

  makeFlow( * right_nodes.Get(3), right_network_interfaces.Get(4), 
              * left_nodes.Get(3), 8080, 200, 1000, DataRate( data_rate ), 
              1, 2, 20);

  makeFlow( * right_nodes.Get(3), right_network_interfaces.Get(4), 
              * left_nodes.Get(2), 808, 200, 1000, DataRate( data_rate ), 
              1, 2, 20);

  makeFlow( * right_nodes.Get(3), right_network_interfaces.Get(4), 
              * left_nodes.Get(1), 800, 200, 1000, DataRate( data_rate ), 
              1, 2, 20);

  makeFlow( * right_nodes.Get(3), right_network_interfaces.Get(4), 
              * left_nodes.Get(0), 80, 200, 1000, DataRate( data_rate ), 
              1, 2, 20);

  makeFlow( * right_nodes.Get(2), right_network_interfaces.Get(3), 
              * left_nodes.Get(0), 8080, 200, 1000, DataRate( data_rate ), 
              1, 2, 20);


  makeFlow( * right_nodes.Get(2), right_network_interfaces.Get(3), 
              * left_nodes.Get(1), 80, 200, 1000, DataRate( data_rate ), 
              1, 2, 20);


  //Config::Connect("/NodeList/11/DeviceList/0/$ns3::CsmaNetDevice/MacRx", MakeCallback(&RxTrace));
  Config::Connect("/NodeList/11/DeviceList/0/$ns3::CsmaNetDevice/PhyRxEnd", MakeCallback(&RxTrace));
  Config::Connect("/NodeList/10/DeviceList/0/$ns3::CsmaNetDevice/PhyRxEnd", MakeCallback(&RxTrace));
  std::cout << Config::ConnectFailSafe("/NodeList/*/DeviceList/*/PhyRxDrop", MakeCallback(&RxDrop)) << std::endl;
  std::cout << Config::ConnectFailSafe("/NodeList/*/DeviceList/*/PhyTxDrop", MakeCallback(&RxDrop)) << std::endl;
  std::cout << Config::ConnectFailSafe("/NodeList/*/DeviceList/*/MacTxDrop", MakeCallback(&RxDrop)) << std::endl;
  std::cout << Config::ConnectFailSafe("/NodeList/*/DeviceList/*/MacTxBackoff", MakeCallback(&RxDrop)) << std::endl;
  std::cout << Config::ConnectFailSafe("/NodeList/*/DeviceList/*/$ns3::CsmaNetDevice/TxQueue/DropBeforeEnqueue", MakeCallback(&RxDrop)) << std::endl;

/*
  UdpEchoServerHelper echoServer (9);

  ApplicationContainer serverApps = echoServer.Install (right_nodes.Get (3));
  serverApps.Start (Seconds (1.0));
  serverApps.Stop (Seconds (10.0));

  UdpEchoClientHelper echoClient (right_network_interfaces.GetAddress (4), 9);
  echoClient.SetAttribute ("MaxPackets", UintegerValue (1));
  echoClient.SetAttribute ("Interval", TimeValue (Seconds (1.0)));
  echoClient.SetAttribute ("PacketSize", UintegerValue (1024));

  ApplicationContainer clientApps = echoClient.Install (left_nodes.Get(3));
  clientApps.Start (Seconds (2.0));
  clientApps.Stop (Seconds (10.0));

  Ipv4GlobalRoutingHelper::PopulateRoutingTables ();
  */


  /*

  uint16_t sinkPort = 8080;
  Address sinkAddress (InetSocketAddress (interfaces.GetAddress (1), sinkPort));
  PacketSinkHelper packetSinkHelper ("ns3::TcpSocketFactory", InetSocketAddress (Ipv4Address::GetAny (), sinkPort));
  ApplicationContainer sinkApps = packetSinkHelper.Install (nodes.Get (1));
  sinkApps.Start (Seconds (0.));
  sinkApps.Stop (Seconds (20.));

  Ptr<Socket> ns3TcpSocket = Socket::CreateSocket (nodes.Get (0), TcpSocketFactory::GetTypeId ());

  Ptr<MyApp> app = CreateObject<MyApp> ();
  app->Setup (ns3TcpSocket, sinkAddress, 1040, 1000, DataRate ("1Mbps"));
  nodes.Get (0)->AddApplication (app);
  app->SetStartTime (Seconds (1.));
  app->SetStopTime (Seconds (20.));

  AsciiTraceHelper asciiTraceHelper;
  Ptr<OutputStreamWrapper> stream = asciiTraceHelper.CreateFileStream ("sixth.cwnd");
  ns3TcpSocket->TraceConnectWithoutContext ("CongestionWindow", MakeBoundCallback (&CwndChange, stream));

  PcapHelper pcapHelper;
  Ptr<PcapFileWrapper> file = pcapHelper.CreateFile ("sixth.pcap", std::ios::out, PcapHelper::DLT_PPP);
  devices.Get (1)->TraceConnectWithoutContext ("PhyRxDrop", MakeBoundCallback (&RxDrop, file));

  */


  Ipv4GlobalRoutingHelper::PopulateRoutingTables ();

  AsciiTraceHelper ascii;
  csma_helper.EnableAscii(ascii.CreateFileStream("output/please.tr"), right_nodes );
  csma_helper.EnablePcap("output/please_man", right_nodes);

  Simulator::Run ();
  Simulator::Destroy ();





  double_t throughput = (rec * 8) / (max_time - min_time);
  std::cout << "Received bytes: " << rec << std::endl;
  std::cout << "Total time: " << max_time - min_time << std::endl;
  std::cout << "Start time: " << min_time << " End time: " << max_time << std::endl;
  std::cout << "Throughput: " << throughput << std::endl;

  return 0;
}
