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

#include <vector>
#include <cstdlib>
#include <ctime>


#include "ns3/core-module.h"
#include "ns3/internet-module.h"
#include "ns3/internet-apps-module.h"
#include "ns3/mobility-module.h"
#include "ns3/spectrum-module.h"
#include "ns3/propagation-module.h"
#include "ns3/sixlowpan-module.h"
#include "ns3/lr-wpan-module.h"
#include "ns3/csma-module.h"
#include "ns3/ethernet-header.h"
#include "ns3/ipv6-l3-protocol.h"
#include "ns3/ipv6-static-routing-helper.h"
#include "ns3/traffic-control-module.h"
#include "ns3/point-to-point-module.h"

#include "ns3/applications-module.h"
#include "ns3/sixlowpan-net-device.h"

#include "CustomTcpFlow.h"

#define PURPLE_CODE "\033[95m"
#define CYAN_CODE "\033[96m"
#define TEAL_CODE "\033[36m"
#define BLUE_CODE "\033[94m"
#define GREEN_CODE "\033[32m"
#define YELLOW_CODE "\033[33m"
#define LIGHT_YELLOW_CODE "\033[93m"
#define RED_CODE "\033[91m"
#define BOLD_CODE "\033[1m"
#define END_CODE "\033[0m"




// Default Network Topology
//
//     n2  n3  ...... nk                                          nk+1      nk+2  
//      |   |   |  |  |                                             nk+3        nk+4
//     ------------------     ---- n0 -------------- n1          ......      .......
//                                    point-to-point             ......     .......
//                                                                  .....   .....
//         CSMA                                                          n
//                                                                     LrWpan     


using namespace ns3;
NS_LOG_COMPONENT_DEFINE ("TaskA");


std::vector<uint32_t> availablePorts;
uint32_t nodes = 60;
uint32_t flows = 15;
uint32_t vel = 5;
uint32_t packetSize = 80;
uint32_t packetsPerSec = 500;
uint32_t eachFlowPacket = 50;
double_t errorModel = 0;   
uint32_t left_nodes = 2;
uint32_t right_nodes = 2;

uint32_t startTime = 2;
uint32_t stopTime = 50;

NodeContainer Nodes, LeftNodes, RightNodes, RouterNodes;
PointToPointHelper p2pHelper;
CsmaHelper csma;
NetDeviceContainer RouterDevices, LeftDevices, RightDevices, SixLowPanDevices;
MobilityHelper mobility;
LrWpanHelper lrwapnHelper;
SixLowPanHelper sixLowPanHelper;
InternetStackHelper stack;
Ipv6AddressHelper address;
Ipv6StaticRoutingHelper routingHelper;
Ipv6InterfaceContainer RouterInterfaces, LeftInterfaces, RightInterfaces;

uint32_t flow_id = 0;

bool bql = true;
bool sack = true;
uint32_t queyeHoldTime = 1000;
std::string queueSize = "50p";
uint32_t initCwnd = 10;
uint32_t delAckCount = 2;
uint32_t sendBuffSize = 1 << 21;      
uint32_t recvBuffSize = 1 << 21;       
std::string queueDisc = "ns3::FifoQueueDisc";
std::string tcp_protocol = "ns3::TcpNewReno";
std::string recovery = "ns3::TcpClassicRecovery";
std::vector< Ptr<CustomTcpFlow> > tcpFlows;



void setupWires(){
    csma.SetDeviceAttribute("Mtu", UintegerValue(65535));
    csma.SetChannelAttribute ("DataRate", StringValue("1000Mbps"));
    csma.SetChannelAttribute ("Delay", TimeValue (MilliSeconds (5)));

    p2pHelper.SetDeviceAttribute ("DataRate", StringValue ("1000Mbps"));
    p2pHelper.SetChannelAttribute ("Delay", TimeValue (MilliSeconds (10)));
}

void setUpNodes(){
    
    Nodes.Create(nodes);
    LeftNodes.Add(Nodes.Get(0));
    RightNodes.Add(Nodes.Get(1));
    RouterNodes.Add(Nodes.Get(0));
    RouterNodes.Add(Nodes.Get(1));

    for(uint32_t i=0; i<left_nodes-1; i++) LeftNodes.Add(Nodes.Get(i+2));
    for(uint32_t i=0; i<right_nodes-1; i++) RightNodes.Add(Nodes.Get(i+left_nodes+1));

    setupWires();

    RouterDevices = p2pHelper.Install(RouterNodes);
    LeftDevices = csma.Install(LeftNodes);
    
    mobility.SetMobilityModel ("ns3::ConstantPositionMobilityModel");
    mobility.SetPositionAllocator ("ns3::GridPositionAllocator",
                                    "MinX", DoubleValue (0.0),
                                    "MinY", DoubleValue (0.0),
                                    "DeltaX", DoubleValue (80),
                                    "DeltaY", DoubleValue (80),
                                    "GridWidth", UintegerValue (10),
                                    "LayoutType", StringValue ("RowFirst"));
    mobility.SetMobilityModel ("ns3::ConstantPositionMobilityModel");
    mobility.Install (RightNodes);
    
    RightDevices = lrwapnHelper.Install (RightNodes);
    lrwapnHelper.AssociateToPan(RightDevices, 0);
    
    stack.Install(Nodes);

    SixLowPanDevices = sixLowPanHelper.Install (RightDevices);

    address.SetBase (Ipv6Address ("2001:1::"), Ipv6Prefix (64));
    LeftInterfaces = address.Assign(LeftDevices);
    LeftInterfaces.SetForwarding(0, true);
    LeftInterfaces.SetDefaultRouteInAllNodes(0);

    address.SetBase (Ipv6Address ("2001:2::"), Ipv6Prefix (64));
    RouterInterfaces = address.Assign(RouterDevices);
    RouterInterfaces.SetForwarding(0, true);
    RouterInterfaces.SetForwarding(1, true);

    address.SetBase (Ipv6Address ("2001:3::"), Ipv6Prefix (64));
    RightInterfaces = address.Assign (SixLowPanDevices);
    RightInterfaces.SetForwarding (0, true);
    RightInterfaces.SetDefaultRouteInAllNodes (0);

    for (uint32_t i = 0; i < SixLowPanDevices.GetN (); i++)
        {
        Ptr<NetDevice> dev = SixLowPanDevices.Get (i);
        dev->SetAttribute ("UseMeshUnder", BooleanValue (true));
        dev->SetAttribute ("MeshUnderRadius", UintegerValue (10));
        }


    // for(uint32_t i=0; i<Nodes.GetN(); i++){
    //     Ptr<Ipv6> ipv6 = Nodes.Get(i)->GetObject<Ipv6> ();
    //     std::cout << "Node: " << i << std::endl;
        
    //     uint32_t x = ipv6->GetNInterfaces();
    //     for(uint32_t j=0; j<x; j++){
    //         uint32_t y = ipv6->GetNAddresses(j);
    //         for(uint32_t k=0; k<y; k++) std::cout << i << "," << j << " " << ipv6->GetAddress(j,k) << std::endl;
    //     }

    //     std::cout << std::endl;
    // }


    // AsciiTraceHelper asciiTraceHelper;
    // Ptr<OutputStreamWrapper> stream = asciiTraceHelper.CreateFileStream ("output/routing-table.txt");
    // Ipv6RoutingHelper::PrintRoutingTableAllAt (Seconds(8), stream);


    // Ipv6Address addr = RightInterfaces.GetAddress(0, 1);
    // std::cout << addr << " " << addr.CombinePrefix(64) << std::endl;



//    // manually inject a static route to the second router.
    Ptr<Ipv6StaticRouting> routing1 = routingHelper.GetStaticRouting (Nodes.Get(0)->GetObject<Ipv6> ());
    routing1->AddNetworkRouteTo (RightInterfaces.GetAddress(0,1).CombinePrefix(64),  Ipv6Prefix(64), 
                                RouterInterfaces.GetAddress(1,1), 
                                RightInterfaces.GetInterfaceIndex (0));
    Ptr<Ipv6StaticRouting> routing2 = routingHelper.GetStaticRouting (Nodes.Get(1)->GetObject<Ipv6> ());
    routing2->AddNetworkRouteTo (LeftInterfaces.GetAddress(0,1).CombinePrefix(64),  Ipv6Prefix(64), 
                                RouterInterfaces.GetAddress(0,1), 
                                RightInterfaces.GetInterfaceIndex (1));

}





void setupFlow(Ptr<Node> src, Ptr<Node> dest){

    uint16_t sinkPort = availablePorts[dest->GetId()]++;
    Ptr<Ipv6> ipv6 = dest->GetObject<Ipv6> ();
    Address sinkAddress (Inet6SocketAddress ( ipv6->GetAddress(1, 1).GetAddress(), sinkPort));

    ObjectFactory fact;
    fact.SetTypeId ("ns3::PacketSink");
    fact.Set ("Protocol", StringValue ("ns3::TcpSocketFactory"));
    fact.Set ("Local", AddressValue(Inet6SocketAddress (Ipv6Address::GetAny (), sinkPort)));

    Ptr<Application> sinkApp = fact.Create<Application> ();
    dest->AddApplication (sinkApp);
    sinkApp->SetStartTime (Seconds (startTime));
    sinkApp->SetStopTime (Seconds (stopTime));

    Ptr<Socket> ns3TcpSocket = Socket::CreateSocket (src, TcpSocketFactory::GetTypeId ());
    Ptr<CustomTcpFlow> app = CreateObject<CustomTcpFlow> ();
    app->Setup(flow_id++, src->GetId(), dest->GetId(), packetSize, eachFlowPacket, packetsPerSec, ns3TcpSocket, 
                DynamicCast<PacketSink> (sinkApp), sinkAddress);
    src->AddApplication (app);
    app->SetStartTime (Seconds (startTime + 1));
    app->SetStopTime (Seconds (stopTime));

    tcpFlows.push_back(app);
}

void initiateDefaults(){
    Config::SetDefault ("ns3::TcpL4Protocol::SocketType", StringValue (tcp_protocol));
    Config::SetDefault ("ns3::TcpSocket::SndBufSize", UintegerValue (sendBuffSize));
    Config::SetDefault ("ns3::TcpSocket::RcvBufSize", UintegerValue (recvBuffSize));
    Config::SetDefault ("ns3::TcpSocket::InitialCwnd", UintegerValue (initCwnd));
    Config::SetDefault ("ns3::TcpSocket::DelAckCount", UintegerValue (delAckCount));
    Config::SetDefault ("ns3::TcpSocketBase::Sack", BooleanValue (sack));
    Config::SetDefault ("ns3::TcpL4Protocol::RecoveryType",
                      TypeIdValue (TypeId::LookupByName (recovery)));
    // Config::SetDefault ("ns3::DropTailQueue<Packet>::MaxSize", QueueSizeValue (QueueSize (queueSize)));
    // Config::SetDefault (queueDisc + "::MaxSize", QueueSizeValue (QueueSize (queueSize)));

    Header *temp = new Ipv6Header();
    uint32_t ipHeaderSize = temp->GetSerializedSize();
    delete temp;
    Header *temp2 = new TcpHeader();
    uint32_t tcpHeaderSize = temp2->GetSerializedSize();
    delete temp2;

    uint32_t segSize = 180 - (20 + ipHeaderSize + tcpHeaderSize);
    Config::SetDefault ("ns3::TcpSocket::SegmentSize", UintegerValue (segSize));
}

void calculateValues(){

    double throughput = 0;
    double endDelay = 0;
    double deliveryRatio = 0;
    double dropRatio = 0;

        for(uint32_t i=0; i<tcpFlows.size(); i++){
        tcpFlows[i]->Print();

        double temp = tcpFlows[i]->m_rxBytes;
        if(tcpFlows[i]->m_maxRecTime != 0) temp /= tcpFlows[i]->m_maxRecTime/1000;
        else temp =0;

        throughput += temp;

        temp = tcpFlows[i]->m_maxRecTime;
        if(tcpFlows[i]->m_rxCount == 0) temp = 0;
        else temp /= tcpFlows[i]->m_rxCount;

        endDelay += temp;

        temp = tcpFlows[i]->m_rxCount;
        if(tcpFlows[i]->m_txCount == 0) temp = 0;
        else temp /= tcpFlows[i]->m_txCount;

        deliveryRatio += temp;

        temp = tcpFlows[i]->m_lostBytes;
        temp /= packetSize;

        if(tcpFlows[i]->m_txCount != 0) 
        dropRatio += temp / tcpFlows[i]->m_txCount;
    }

    throughput = throughput/tcpFlows.size();
    endDelay = endDelay/tcpFlows.size() / 1000;
    deliveryRatio = deliveryRatio/tcpFlows.size();
    dropRatio = dropRatio/tcpFlows.size();

    std::cout << "Node count: " << nodes << " Flow count: " << flows << std::endl;
    std::cout << "Average throughput: " << throughput << std::endl;
    std::cout << "Average endDelay: " << endDelay << std::endl;
    std::cout << "Average deliveryRatio: " << deliveryRatio << std::endl;
    std::cout << "Average dropRatio: " << dropRatio << std::endl;

    std::cout << throughput << " " << endDelay << " " << deliveryRatio << " " << dropRatio << std::endl;
}




int 
main (int argc, char *argv[])
{
    CommandLine cmd;
    cmd.AddValue("node", "Number of nodes in total.", nodes );
    cmd.AddValue("flow", "Number of flows", flows);
    cmd.AddValue("velocity", "Velocity of wireless nodes", vel);
    cmd.AddValue("packetSize", "Size of each packet", packetSize);
    cmd.AddValue("packetRate", "Packet count per second", packetsPerSec);
    cmd.AddValue("eachPacketFlow", "Packet count for each flow", eachFlowPacket);
    cmd.AddValue("errorRate", "Mac level forced error rate = errorRate/10000", errorModel);

    cmd.Parse(argc, argv);

    if(nodes < 4) return 0;
    else if(nodes >= 4){
        left_nodes = nodes/2;
        right_nodes = nodes - left_nodes;
        for(uint32_t i=0; i<nodes; i++) availablePorts.push_back(8080);

        errorModel /= 10000;
    } 
    initiateDefaults();
    setUpNodes();

    srand(time(0));
    for(uint32_t i=0; i<flows; i++){
        
        uint32_t s, d;
        d = (uint32_t) (rand() % (left_nodes-1));
        s = (uint32_t) (rand() % (right_nodes-1));

        d += 2;
        s += left_nodes+1;
        
        setupFlow(Nodes.Get(s), Nodes.Get(d));
    }


    Simulator::Stop(Seconds(stopTime+1));
    Simulator::Run();
    Simulator::Destroy();

    calculateValues();

  return 0;
}

