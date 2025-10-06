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
#include "ns3/network-module.h"
#include "ns3/csma-module.h"
#include "ns3/internet-module.h"
#include "ns3/point-to-point-module.h"
#include "ns3/applications-module.h"
#include "ns3/ipv4-global-routing-helper.h"
#include "ns3/bridge-module.h"
#include "ns3/flow-monitor-module.h"
#include "ns3/traffic-control-module.h"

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
//     n2  n3  ...... nk                                    10.1.3.0
//      |   |   |  |  |                  10.1.1.0            
//     ------------------ b1 ---- n0 -------------- n1 ----- b2 ------------------
//         10.1.2.0                    point-to-point             |    |    |    |
//                                                               nk+1     nk+..
//                                                                    nk+..      n


using namespace ns3;
NS_LOG_COMPONENT_DEFINE ("TaskA");


std::vector<uint32_t> availablePorts;
uint32_t nodes = 100;
uint32_t flows = 10;
uint32_t vel = 0;
uint32_t packetSize = 1024;
uint32_t packetsPerSec = 500;
uint32_t eachFlowPacket = 1000;
double_t errorModel = 2;   
uint32_t left_nodes = 2;
uint32_t right_nodes = 2;

uint32_t startTime = 2;
uint32_t stopTime = 100;

NodeContainer Nodes, LeftNodes, RightNodes, BridgeNodes, RouterNodes;
BridgeHelper bridge;
PointToPointHelper p2pHelper;
CsmaHelper csma1, csma2;
NetDeviceContainer RouterDevices, LeftDevices, RightDevices, BridgeDevices1, BridgeDevices2;
InternetStackHelper stack;
Ipv4AddressHelper address;
Ipv4InterfaceContainer RouterInterfaces, LeftInterfaces, RightInterfaces;

uint32_t flow_id = 0;

bool bql = true;
bool sack = true;
uint32_t queyeHoldTime = 1000;
std::string queueSize = "50p";
uint32_t initCwnd = 10;
uint32_t delAckCount = 2;
uint32_t sendBuffSize = 4194304;
uint32_t recvBuffSize = 6291456;
std::string queueDisc = "ns3::FifoQueueDisc";
std::string tcp_protocol = "ns3::TcpNewReno";
std::string recovery = "ns3::TcpClassicRecovery";
std::vector< Ptr<CustomTcpFlow> > tcpFlows;




void setupWires(){
    csma1.SetDeviceAttribute("Mtu", UintegerValue(65535));
    csma1.SetChannelAttribute ("DataRate", StringValue("1000Mbps"));
    csma1.SetChannelAttribute ("Delay", TimeValue (MilliSeconds (5)));

    csma2.SetDeviceAttribute("Mtu", UintegerValue(65535));
    csma2.SetChannelAttribute ("DataRate", StringValue("1000Mbps"));
    csma2.SetChannelAttribute ("Delay", TimeValue (MilliSeconds (5)));


    p2pHelper.SetDeviceAttribute ("DataRate", StringValue ("10Mbps"));
    p2pHelper.SetChannelAttribute ("Delay", TimeValue (MilliSeconds (10)));
}

void setUpNodes(){
    
    Nodes.Create(nodes+2);
    LeftNodes.Add(Nodes.Get(0));
    RightNodes.Add(Nodes.Get(1));
    RouterNodes.Add(Nodes.Get(0));
    RouterNodes.Add(Nodes.Get(1));
    BridgeNodes.Add(Nodes.Get(nodes));
    BridgeNodes.Add(Nodes.Get(nodes+1));

    for(uint32_t i=0; i<left_nodes-1; i++) LeftNodes.Add(Nodes.Get(i+2));
    for(uint32_t i=0; i<right_nodes-1; i++) RightNodes.Add(Nodes.Get(i+left_nodes+1));

    setupWires();

    RouterDevices = p2pHelper.Install(RouterNodes);

    for(uint32_t i=0; i<left_nodes; i++){
        NetDeviceContainer temp = csma1.Install(NodeContainer( LeftNodes.Get(i), BridgeNodes.Get(0) ));
        LeftDevices.Add( temp.Get(0) );
        BridgeDevices1.Add( temp.Get(1) );

    }
    bridge.Install( BridgeNodes.Get(0), BridgeDevices1);

    for(uint32_t i=0; i<right_nodes; i++){
        NetDeviceContainer temp = csma2.Install(NodeContainer( RightNodes.Get(i), BridgeNodes.Get(1) ));
        RightDevices.Add( temp.Get(0) );
        BridgeDevices2.Add( temp.Get(1) );

    }
    bridge.Install( BridgeNodes.Get(1), BridgeDevices2);

    stack.Install(Nodes);

    TrafficControlHelper tch;
    tch.SetRootQueueDisc (queueDisc);

    if (bql) tch.SetQueueLimits ("ns3::DynamicQueueLimits", "HoldTime", TimeValue(MilliSeconds(queyeHoldTime)) );
        
    tch.Install (RightDevices);
    tch.Install (LeftDevices);
  
    
    address.SetBase("10.1.1.0", "255.255.255.0");
    RouterInterfaces = address.Assign(RouterDevices);
    
    address.SetBase("10.1.2.0", "255.255.255.0");
    LeftInterfaces = address.Assign(LeftDevices);
    
    address.SetBase("10.1.3.0", "255.255.255.0");
    RightInterfaces = address.Assign(RightDevices);

    Ipv4GlobalRoutingHelper::PopulateRoutingTables();
}

void setupFlow(Ptr<Node> src, Ptr<Node> dest){

    Ptr<Ipv4> ipv4 = dest->GetObject<Ipv4> ();
    Ptr<Ipv4Interface> interface =  ipv4->GetObject<Ipv4L3Protocol> ()->GetInterface (1);
    uint16_t sinkPort = availablePorts[dest->GetId()]++;

    Ptr<RateErrorModel> em = CreateObject<RateErrorModel> ();
    em->SetAttribute ("ErrorRate", DoubleValue (errorModel));
    dest->GetDevice(0)->SetAttribute ("ReceiveErrorModel", PointerValue (em));

    Address sinkAddress (InetSocketAddress (interface->GetAddress(0).GetAddress(), sinkPort));

    ObjectFactory fact;
    fact.SetTypeId ("ns3::PacketSink");
    fact.Set ("Protocol", StringValue ("ns3::TcpSocketFactory"));
    fact.Set ("Local", AddressValue(InetSocketAddress (Ipv4Address::GetAny (), sinkPort)));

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
    Config::SetDefault ("ns3::DropTailQueue<Packet>::MaxSize", QueueSizeValue (QueueSize (queueSize)));
    Config::SetDefault (queueDisc + "::MaxSize", QueueSizeValue (QueueSize (queueSize)));
}

void calculateValues(){

    double throughput = 0;
    double endDelay = 0;
    double deliveryRatio = 0;
    double dropRatio = 0;

        for(uint32_t i=0; i<tcpFlows.size(); i++){
        tcpFlows[i]->Print();

        double temp = tcpFlows[i]->m_rxBytes;
        temp /= tcpFlows[i]->m_maxRecTime/1000;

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
        s = (uint32_t) (rand() % (left_nodes-1));
        d = (uint32_t) (rand() % (right_nodes-1));

        s += 2;
        d += left_nodes+1;
        setupFlow(Nodes.Get(s), Nodes.Get(d));
    }

    Simulator::Stop(Seconds(stopTime+1));
    Simulator::Run();
    Simulator::Destroy();

    calculateValues();

  return 0;
}
