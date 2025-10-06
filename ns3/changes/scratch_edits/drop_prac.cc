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
#include "ns3/internet-module.h"
#include "ns3/point-to-point-module.h"
#include "ns3/applications-module.h"

// Default Network Topology
//
//       10.1.1.0         10.1.3.0      10.1.2.0
// n0 -------------- n2 ----------- n3 ----------- n1
//                      point-to-point
//
 
using namespace ns3;

NS_LOG_COMPONENT_DEFINE ("FirstScriptExample");



void packetsInQueue(std::string context, uint32_t oldValue, uint32_t newValue){
  //std::cout << "Packet count in queue at " << Simulator::Now() << ": " << oldValue << " -> " << newValue << std::endl;
}
void queueDrop(std::string context, Ptr< const Packet > packet){
  //std::cout << "Packet drop at " << Simulator::Now() << ": " << packet->GetSize() << std::endl;
}
void Received(std::string context, Ptr< const Packet > packet){
  std::cout << "Packet received at " << Simulator::Now() << ": " << packet->GetSize() << std::endl;
}





void Received_Server(Ptr< const Packet > packet){
  //std::cout << "Packet received at " << Simulator::Now() << ": " << packet->GetSize() << std::endl;
}

void socket_check(){
  NodeContainer bleh;
  for(uint32_t i=0; i<NodeList::GetNNodes(); i++) bleh.Add(NodeList::GetNode(i));


  for(uint32_t i=0; i<bleh.GetN(); i++){
    

    for(uint32_t j=0; j<bleh.Get(i)->GetNApplications(); j++){
      Ptr<Application> app = bleh.Get(i)->GetApplication(j);

      Ptr<UdpEchoServer> srvr = app->GetObject<UdpEchoServer>();
      
      std::cout << "node " << i << " app " << j << std::endl;
      if(srvr) {
        std::cout << "Paise server" << std::endl;
        srvr->TraceConnectWithoutContext("Rx", MakeCallback(& Received_Server));

        Ptr<UdpSocket> sckt = srvr->GetObject<UdpSocket>();
        if(sckt) std::cout << "Voila!!" << std::endl;
      }

    }
  }
}


int
main (int argc, char *argv[])
{
  CommandLine cmd (__FILE__);
  cmd.Parse (argc, argv);


  NodeContainer terminal_nodes, router_nodes;
  terminal_nodes.Create (2);
  router_nodes.Create(2);

  PointToPointHelper pointToPoint;
  NetDeviceContainer terminal_devices_left, terminal_devices_right, router_devices;

  pointToPoint.SetDeviceAttribute ("DataRate", StringValue ("100Mbps"));
  pointToPoint.SetChannelAttribute ("Delay", StringValue ("2ms"));
  terminal_devices_left = pointToPoint.Install (  NodeContainer(  router_nodes.Get(0), terminal_nodes.Get(0)   )  );
  terminal_devices_right = pointToPoint.Install (  NodeContainer(  router_nodes.Get(1), terminal_nodes.Get(1)   )  );

  pointToPoint.SetDeviceAttribute ("DataRate", StringValue ("1Mbps"));
  pointToPoint.SetChannelAttribute ("Delay", StringValue ("2ms"));
  router_devices = pointToPoint.Install (router_nodes);

  InternetStackHelper stack;
  stack.Install (terminal_nodes);
  stack.Install (router_nodes);


  Ipv4AddressHelper address;
  Ipv4InterfaceContainer terminal_interfaces_left, terminal_interfaces_right, router_interfaces;

  address.SetBase ("10.1.1.0", "255.255.255.0");
  terminal_interfaces_left = address.Assign (terminal_devices_left);

  address.SetBase ("10.1.2.0", "255.255.255.0");
  terminal_interfaces_right = address.Assign (terminal_devices_right);

  address.SetBase ("10.1.3.0", "255.255.255.0");
  router_interfaces = address.Assign (router_devices);



  Ipv4GlobalRoutingHelper::PopulateRoutingTables();







  UdpEchoServerHelper echoServer (9);

  ApplicationContainer serverApps = echoServer.Install (terminal_nodes.Get (1));
  serverApps.Start (Seconds (1.0));
  serverApps.Stop (Seconds (100.0));

  UdpEchoClientHelper echoClient (terminal_interfaces_right.GetAddress (1), 9);
  echoClient.SetAttribute ("MaxPackets", UintegerValue (10000000));
  echoClient.SetAttribute ("Interval", TimeValue (Seconds (0.001)));
  echoClient.SetAttribute ("PacketSize", UintegerValue (2048));

  ApplicationContainer clientApps = echoClient.Install (terminal_nodes.Get (0));
  clientApps.Start (Seconds (2.0));
  clientApps.Stop (Seconds (100.0));



  socket_check();
  Simulator::Schedule(Seconds(1.5), &socket_check);

  std::cout << "Connecting traceSink: " << Config::ConnectFailSafe("NodeList/*/DeviceList/*/$ns3::PointToPointNetDevice/TxQueue/PacketsInQueue", 
            MakeCallback(&packetsInQueue)) << std::endl;

  std::cout << "Connecting traceSink: " << Config::ConnectFailSafe("NodeList/*/DeviceList/*/$ns3::PointToPointNetDevice/TxQueue/Drop", 
            MakeCallback(&queueDrop)) << std::endl;

  std::cout << "Connecting traceSink: " << Config::ConnectFailSafe("NodeList/*/DeviceList/*/$ns3::PointToPointNetDevice/TxQueue/DropBeforeEnqueue", 
            MakeCallback(&queueDrop)) << std::endl;

  std::cout << "Connecting traceSink: " << Config::ConnectFailSafe("NodeList/*/DeviceList/*/$ns3::PointToPointNetDevice/TxQueue/DropAfterDequeue", 
            MakeCallback(&queueDrop)) << std::endl;



  // std::cout << "Connecting traceSink: " << Config::ConnectFailSafe("NodeList/*/ApplicationList/*/$ns3::UdpEchoServer/Rx", 
  //           MakeCallback(&Received)) << std::endl;



  AsciiTraceHelper ascii;
  pointToPoint.EnableAsciiAll("output/drop_prac.tr");



  Simulator::Run ();
  Simulator::Destroy ();
  return 0;
}
