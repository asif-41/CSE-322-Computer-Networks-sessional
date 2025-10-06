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


//  
//  
//      ./waf --run "scratch/test_modify --Name=hehe --N=10 --boolean"  
//      ./waf --run "scratch/test_modify --PrintHelp"
//      ./waf --run scratch/test_modify --command-template="gdb --args %s --Name=Hehe --N=2"
//
//



void bleh(uint32_t n){
    int k = 32 / (n-2);
    std::cout << k << std::endl;
}



int
main (int argc, char *argv[])
{
  CommandLine cmd (__FILE__);

  uint32_t n;
  std::string name;

  cmd.AddValue("Name", "Naam de!", name);
  cmd.AddValue("N", "Naam de!", n);
  cmd.Parse (argc, argv);

  std::cout << name << std::endl;
  std::cout << n << std::endl;
  bleh(n);

  Simulator::Run ();
  Simulator::Destroy ();
  return 0;
}
