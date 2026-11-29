
package pkg212_project2;

import java.io.File;
import java.io.FileNotFoundException;
import java.util.Scanner; 

public class RideSharingSystem implements IRideSharingSystem {
    
    private IBST <Integer, IRider> ridersById ;
    private IBST <String, IBST <Integer, IRider>> ridersByName ;
    private IBST <String, IBST <Integer, IRider>> ridersByHomeCity ;
    
    private IBST <Integer, IDriver> driversById ;
    private IBST <String, IDriver> driversByPlate ;
    private IBST <VehicleType, IBST<Integer, IDriver>> driversByVehicleType ;
    
    private IBST <Integer, IRide> ridesById ;
    private IBST <String, IBST <Integer, IRide>> ridesByPickupLocation ;
    private IBST <IDateTime, IBST <Integer, IRide>> ridesByPickupTime ;

    private int nextRideId ;
    
    
    public RideSharingSystem () {
        ridersById = new BST <Integer, IRider> () ;
        ridersByName = new BST <String, BST <Integer, IRider>> () ;
        ridersByHomeCity = new BST <String, BST <Integer, IRider>> () ;
        
        driversById = new BST <Integer, IDriver> () ;
        driversByPlate = new BST <String, IDriver> () ;
        driversByVehicleType = new BST <IDateTime, BST <Integer, IRide>> () ;
        
        ridesById = new BST <Integer, IRide> () ;
        ridesByPickupLocation = new BST <String, BST <Integer, IRide>> () ;
        ridesByPickupTime = new BST <IDateTime, BST <Integer, IRide>> () ;
        
        nextRideId = 1 ;     
    }
    
    private <K extends Comparable<K>, T> void addToIndex(IBST<K, IBST<Integer, T>> index, K key, int id, T obj) {
        if ( index.findKey(key))
            index.retrieve().insert(id, obj);
        else {
            IBST <Integer, T> inner = new BST <Integer, T>();
            inner.insert(id, obj);
            index.insert(key, inner);
        }
    }
    
    private <K extends Comparable<K>, T> void removeFromIndex(IBST<K, IBST<Integer, T>> index, K key, int id) {
        if ( ! index.findKey ( key ))
            return ;
        else {
            IBST <Integer, T> inner = index.retrieve() ;
            inner.removeKey ( id ) ;
            
            if ( inner.empty() )
                index.removeKey( key ) ;
            
        }
    }
    
    private <K extends Comparable<K>, T> LinkedList<T> listOf(IBST<K, IBST<Integer, T>> index, K key) {
        if ( ! index.findKey( key ) )
            return new LinkedList <T> () ;
        return index.retrieve().inOrder() ;
    }
    
    
    
    
 
}
