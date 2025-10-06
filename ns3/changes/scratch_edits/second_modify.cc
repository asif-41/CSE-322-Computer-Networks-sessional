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

using namespace ns3;
NS_LOG_COMPONENT_DEFINE ("SecondScriptExampleModified");



// Default Network Topology
//
//  n0   n1   n2   n3
//   |    |    |    |                 10.1.3.0       
//   ================  ---------- r1 ---------- r2 ------------  n4   n5   n6   n7
//     LAN 10.1.1.0                 point-to-point                |    |    |    |
//                                                                ================
//                                                                  LAN 10.1.2.0
//
//



//For colorful console printing
/*
 * Usage example :
 *    std::cout << BOLD_CODE << "some bold text << END_CODE << std::endl;
 *
 *    std::cout << YELLOW_CODE << BOLD_CODE << "some bold yellow text << END_CODE << std::endl;
 *
 */
#define YELLOW_CODE "\033[33m"
#define TEAL_CODE "\033[36m"
#define BOLD_CODE "\033[1m"
#define RED_CODE "\033[91m"
#define END_CODE "\033[0m"

uint32_t total_client_tx = 0;
uint32_t total_client_rx = 0;
uint32_t total_server_tx = 0;
uint32_t total_server_rx = 0;




void
CheckQueueSize (std::string context, uint32_t before, uint32_t after)
{
  std::cout << YELLOW_CODE << context << END_CODE << std::endl;
  std::cout << "\tTxQueue Size = " << after << std::endl;
}

void
BackoffTrace (std::string context, Ptr<const Packet> packet)
{
  std::cout << YELLOW_CODE << context << END_CODE << std::endl;
  EthernetHeader hdr;
  if (packet->PeekHeader (hdr))
    {
      std::cout << "\t" << Now() <<  " Packet from " << hdr.GetSource () << " to " << hdr.GetDestination () << " is experiencing backoff" << std::endl;
    }
}

void ClientTx (std::string context, Ptr<const Packet> packet)
{
  total_client_tx++;
}
void ClientRx (std::string context, Ptr<const Packet> packet)
{
  total_client_rx++;
}
void ServerTx (std::string context, Ptr<const Packet> packet)
{
  total_server_tx++;
}
void ServerRx (std::string context, Ptr<const Packet> packet)
{
  total_server_rx++;
}







int 
main (int argc, char *argv[])
{

  uint32_t n1 = 4;
  uint32_t n2 = 4;
  uint32_t r = 2;

  CommandLine cmd;
  cmd.AddValue("n1", "Number of LAN 1 nodes", n1);
  cmd.AddValue("n2", "Numver of LAN 2 nodes", n2);
  cmd.Parse(argc, argv);

  NodeContainer lan1_nodes;
  NodeContainer lan2_nodes;
  NodeContainer router_nodes;

  lan1_nodes.Create(n1);
  lan2_nodes.Create(n2);
  router_nodes.Create(r);
  
  CsmaHelper csma1, csma2;
  NetDeviceContainer lan1_devices, lan2_devices;

  csma1.SetChannelAttribute("Delay", TimeValue(NanoSeconds(6560)));
  csma1.SetChannelAttribute("DataRate", StringValue("100Mbps"));
  
  lan1_nodes.Add(router_nodes.Get(0));
  lan1_devices = csma1.Install(lan1_nodes);

  csma2.SetChannelAttribute("Delay", TimeValue(NanoSeconds(6560)));
  csma2.SetChannelAttribute("DataRate", StringValue("100Mbps"));

  lan2_nodes.Add(router_nodes.Get(1));
  lan2_devices = csma2.Install(lan2_nodes);



  PointToPointHelper pointToPoint;
  pointToPoint.SetDeviceAttribute("DataRate", StringValue("10Mbps"));
  pointToPoint.SetChannelAttribute("Delay", StringValue("2ms"));

  NetDeviceContainer router_devices;
  router_devices = pointToPoint.Install(router_nodes);



  InternetStackHelper stack;
  stack.Install(lan1_nodes);
  stack.Install(lan2_nodes);


  Ipv4InterfaceContainer lan1_interfaces, lan2_interfaces, router_interfaces;
  Ipv4AddressHelper address;
  
  address.SetBase("10.1.1.0", "255.255.255.0");
  lan1_interfaces = address.Assign(lan1_devices);
  
  address.SetBase("10.1.2.0", "255.255.255.0");
  lan2_interfaces = address.Assign(lan2_devices);
  
  address.SetBase("10.1.3.0", "255.255.255.0");
  router_interfaces = address.Assign(router_devices);
  



  UdpEchoServerHelper echoServer(9);
  ApplicationContainer serverApps = echoServer.Install(lan2_nodes);
  serverApps.Start(Seconds(1.0));
  serverApps.Stop(Seconds(10.0));

  UdpEchoClientHelper echoClient(lan2_interfaces.GetAddress(0), 9);
  echoClient.SetAttribute("MaxPackets", UintegerValue(100));
  echoClient.SetAttribute("Interval", TimeValue(MilliSeconds(200)));
  echoClient.SetAttribute("PacketSize", UintegerValue(1024));

  NodeContainer client_nodes(lan1_nodes.Get(0), lan1_nodes.Get(1));
  ApplicationContainer clientApps = echoClient.Install(client_nodes);
  clientApps.Start(Seconds(2));
  clientApps.Stop(Seconds(10));

  Ipv4GlobalRoutingHelper::PopulateRoutingTables();




  //Config::Connect("/NodeList/*/DeviceList/*/$ns3::PointToPointNetDevice/TxQueue/PacketsInQueue", MakeCallback(&CheckQueueSize));
  //Config::Connect("/NodeList/*/DeviceList/*/$ns3::CsmaNetDevice/TxQueue/PacketsInQueue", MakeCallback(&CheckQueueSize));

  //Config::Connect("/NodeList/*/DeviceList/*/$ns3::CsmaNetDevice/MacTxBackoff", MakeCallback(&BackoffTrace));
  Config::Connect("/NodeList/*/ApplicationList/*/$ns3::UdpEchoClient/Rx", MakeCallback(&ClientRx));
  Config::Connect("/NodeList/*/ApplicationList/*/$ns3::UdpEchoClient/Tx", MakeCallback(&ClientTx));
  Config::Connect("/NodeList/*/ApplicationList/*/$ns3::UdpEchoServer/Rx", MakeCallback(&ServerRx));
  //Config::Connect("", MakeCallback(&ServerTx));




  csma1.EnablePcap("output/lan1_", lan1_nodes);
  csma2.EnablePcap("output/lan2_", lan2_nodes);
  pointToPoint.EnablePcapAll("output/routers");
  pointToPoint.EnableAscii("output/ascii-p2p", router_nodes);





  Simulator::Stop(Seconds(15));
  Simulator::Run ();

  std::cout << "Client Tx: " << total_client_tx << "\tClient Rx: " << total_client_rx << std::endl;
  std::cout << "Server Rx: " << total_server_rx << std::endl;
  
  Simulator::Destroy ();
  return 0;
}
