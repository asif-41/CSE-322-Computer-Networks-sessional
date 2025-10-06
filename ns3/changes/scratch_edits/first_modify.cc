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
//       10.1.1.0
// n0 -------------- n1
//    point-to-point
//
 
using namespace ns3;

NS_LOG_COMPONENT_DEFINE ("FirstScriptExample");







void RxTrace(std::string context, const Ptr< const Packet > packet, const Address &srcAddress, const Address &destAddress){
  std::cout << "Context: " << context << std::endl;
  std::cout << "\tRx trace: size = " << packet->GetSize() <<
               "\tSrc Address: " << InetSocketAddress::ConvertFrom(srcAddress).GetIpv4() << 
               "\tLocal Address: " << InetSocketAddress::ConvertFrom(destAddress).GetIpv4() << std::endl ;
}

void TxTrace(std::string context, const Ptr< const Packet > packet, const Address &srcAddress, const Address &destAddress){
  std::cout << "Context: " << context << std::endl;
  std::cout << "\tTx trace: size = " << packet->GetSize() <<
               "\tLocal Address: " << InetSocketAddress::ConvertFrom(srcAddress).GetIpv4() << 
               "\tDest Address: " << InetSocketAddress::ConvertFrom(destAddress).GetIpv4() << std::endl ;

}



void MacRxTrace(std::string context, const Ptr< const Packet > packet){
  std::cout << "Context: " << context << std::endl;
  std::cout << "\tRx trace: size = " << packet->GetSize() <<
               "\tTime: " << Simulator::Now();

  //PppHeader hdr;
  EthernetHeader hdr;
  if(packet->PeekHeader(hdr)){
    std::cout << "\tPppHeader size: " << hdr.GetSerializedSize() << std::endl;
  }

}

void MacTxTrace(std::string context, const Ptr< const Packet > packet){
  std::cout << "Context: " << context << std::endl;
  std::cout << "\tTx trace: size = " << packet->GetSize() <<
               "\tTime: " << Simulator::Now();

}







void sendCustomPacket(Ptr<UdpEchoClient> echo_client, Ptr<Packet> packet){
  Ptr<Socket> socket = echo_client->getSocket();
  std::cout << "\tTime: " << Simulator::Now() << " Sending." << std::endl;
  socket->Send(packet);
}




int
main (int argc, char *argv[])
{
  CommandLine cmd (__FILE__);

  std::string name;
  cmd.AddValue("Name", "Naam de!", name);
  cmd.Parse (argc, argv);

  std::cout << name << std::endl;
  
  Time::SetResolution (Time::NS);
  LogComponentEnable ("UdpEchoClientApplication", LOG_LEVEL_INFO);
  LogComponentEnable ("UdpEchoServerApplication", LOG_LEVEL_INFO);

  NodeContainer nodes;
  nodes.Create (2);

  PointToPointHelper pointToPoint;
  pointToPoint.SetDeviceAttribute ("DataRate", StringValue ("5Mbps"));
  pointToPoint.SetChannelAttribute ("Delay", StringValue ("2ms"));

  NetDeviceContainer devices;
  devices = pointToPoint.Install (nodes);

  InternetStackHelper stack;
  stack.Install (nodes);

  Ipv4AddressHelper address;
  address.SetBase ("10.1.1.0", "255.255.255.0");

  Ipv4InterfaceContainer interfaces = address.Assign (devices);

  UdpEchoServerHelper echoServer (9);

  ApplicationContainer serverApps = echoServer.Install (nodes.Get (1));
  serverApps.Start (Seconds (1.0));
  serverApps.Stop (Seconds (10.0));

  UdpEchoClientHelper echoClient (interfaces.GetAddress (1), 9);
  echoClient.SetAttribute ("MaxPackets", UintegerValue (1));
  echoClient.SetAttribute ("Interval", TimeValue (Seconds (1.0)));
  echoClient.SetAttribute ("PacketSize", UintegerValue (2048));

  ApplicationContainer clientApps = echoClient.Install (nodes.Get (0));
  clientApps.Start (Seconds (2.0));
  clientApps.Stop (Seconds (10.0));






  //  Custom packet sending.......

  Packet::EnablePrinting();

  std::string word = "Some text as payload";
  char const *cWord = word.c_str();
  uint8_t *data = new uint8_t[word.size()];
  std::memcpy( data , cWord, word.size());
  Ptr<Packet> packet = Create<Packet> (data, word.size());

  uint32_t sz = packet->GetSize()+1;
  uint8_t *buf = new uint8_t[sz];
  packet->CopyData (buf, sz);
  char *str = new char[sz];
  std::memcpy(str, buf, sz);
  str[sz-1] = '\0'; 

  std::cout << "Printing packet: " << str << " size: " << packet->GetSize() << std::endl;

  Ptr<UdpEchoClient> echo_client = clientApps.Get(0)->GetObject<UdpEchoClient> ();  
  Simulator::Schedule(Seconds(3.0), &sendCustomPacket, echo_client, packet);

  Ptr<NetDevice> bleh = devices.Get(0);
  Simulator::Schedule(Seconds(4.0), &NetDevice::Send, bleh, packet, interfaces.GetAddress (1), 0x0800);







  Config::Connect("/NodeList/*/ApplicationList/*/$ns3::UdpEchoServer/RxWithAddresses", MakeCallback(& RxTrace));
  Config::Connect("/NodeList/*/ApplicationList/*/$ns3::UdpEchoClient/RxWithAddresses", MakeCallback(& RxTrace));
  Config::Connect("/NodeList/*/ApplicationList/*/$ns3::UdpEchoClient/TxWithAddresses", MakeCallback(& TxTrace));

  //Config::Connect("/NodeList/*/DeviceList/*/MacRx", MakeCallback(& MacRxTrace));
  //Config::Connect("/NodeList/*/DeviceList/*/MacTx", MakeCallback(& MacTxTrace));




  AsciiTraceHelper ascii;
  pointToPoint.EnableAsciiAll(ascii.CreateFileStream("output/first.tr"));
  pointToPoint.EnablePcapAll("output/first_");

  Simulator::Run ();
  Simulator::Destroy ();
  return 0;
}
