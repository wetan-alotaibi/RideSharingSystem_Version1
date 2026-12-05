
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
    
    // BONUS switch: true = the ID indexes are balanced, false = normal Phase 2 loading.
    private boolean balanced ;
    
    public RideSharingSystem () {
        ridersById = new BST <Integer, IRider> () ;
        ridersByName = new BST <String, IBST <Integer, IRider>> () ;
        ridersByHomeCity = new BST <String, IBST <Integer, IRider>> () ;
        
        driversById = new BST <Integer, IDriver> () ;
        driversByPlate = new BST <String, IDriver> () ;
        driversByVehicleType = new BST <VehicleType, IBST <Integer, IDriver>> () ;
        
        ridesById = new BST <Integer, IRide> () ;
        ridesByPickupLocation = new BST <String, IBST <Integer, IRide>> () ;
        ridesByPickupTime = new BST <IDateTime, IBST <Integer, IRide>> () ;
        
        nextRideId = 1 ;   
        balanced = false ;
    }
    
    
    // build balanced rider-ID, driver-ID and ride-ID indexes.
    public RideSharingSystem ( boolean balanced ) {
        this () ;
        this.balanced = balanced ;
    }
    
    
    // reading data
        public int loadRidersFromCSV ( String ridersFilePath ) {
           
        int count = 0 ;
        try {
            Scanner file = new Scanner ( new File ( ridersFilePath ) ) ;
            while ( file.hasNextLine() ) {
                String [] f = file.nextLine().split(",") ;
                try {
                    if ( addRider ( new Rider ( Integer.parseInt ( f[0] ) , f[1], f[2], f[3], f[4]  ) ) )
                        count ++ ;
                }
                catch (Exception e) {   }
            }
            file.close() ;
            if ( balanced )                                
                ridersById = balance ( ridersById ) ;
            return count ;
        }
        catch (FileNotFoundException ex) {
            return -1 ;
        }  
    }
      
    // reading data
    public int loadDriversFromCSV ( String driversFilePath ) {
        
        int count = 0 ;
        try {
            Scanner file = new Scanner ( new File ( driversFilePath ) ) ;
            while ( file.hasNextLine() ) {
                String [] f = file.nextLine().split(",") ;
                try {
                    VehicleType type = VehicleType.valueOf ( f[4] ) ;
                    if ( addDriver ( new Driver ( Integer.parseInt ( f[0] ) , f[1], f[2], f[3], type ) ) )
                         count ++ ;
                }
                catch (Exception e) {  }
            }
        file.close() ;
        if ( balanced )                                    
            driversById = balance ( driversById ) ;
        return count ;
        }
        catch (FileNotFoundException ex) {
            return -1 ;   
        }
    }
    
    // reading data
    public int loadRidesFromCSV(String ridesFilePath) {
        int count = 0 ;
        try {
            Scanner file = new Scanner ( new File (ridesFilePath) ) ;
            while ( file.hasNextLine() ) {
                String [] f = file.nextLine().split(",") ;
                try {
                    ITimeSlot slot = new TimeSlot ( DateTime.parse ( f[2] ) , DateTime.parse( f[3] ) ) ;
                    int driverId = Integer.parseInt ( f[5] ) ;
                    int rideId = -1 ;
                    if ( f[0].equals("PRIVATE") ) {
                        int riderId = Integer.parseInt( f[6] ) ;
                        rideId = schedulePrivateRide ( f[1], f[4], slot, riderId, driverId ) ;
                    }
                    else 
                    if ( f[0].equals("SHARED") ) {
                        String[] ids = f[6].split(";") ;      
                        int [] riderIds = new int [ ids.length ] ;
                        for ( int i = 0; i < ids.length; i++ )
                            riderIds[i] = Integer.parseInt( ids[i] ) ;
                        rideId = scheduleSharedRide( f[1], f[4], slot, riderIds, driverId ) ;
                    }
                    if (rideId != -1)
                        count++;
                } 
                catch (Exception e) { }
            }
            file.close();
            if ( balanced )                                // BONUS
                ridesById = balance ( ridesById ) ;
            return count;
        } 
        catch ( FileNotFoundException e ) {
            return -1;
        }
    }
    
    
    public boolean addRider( IRider rider ) {
       if ( rider == null || ridersById.findKey ( rider.getId() ) )
           return false ;
       
       ridersById.insert(rider.getId(), rider ) ;
       addToIndex ( ridersByName, rider.getName(), rider.getId(), rider ) ;
       addToIndex ( ridersByHomeCity, rider.getHomeCity(), rider.getId(), rider ) ;
       return true ;

    }
    
    public IRider searchRiderById (int riderId) {
        if ( ridersById.findKey(riderId) )
            return ridersById.retrieve() ;
        return null ;
    }
    
    public LinkedList<IRider> searchRidersByName(String fullName) {
        return listOf ( ridersByName, fullName ) ;
    }

    public LinkedList<IRider> searchRidersByHomeCity(String homeCity) {
        return listOf ( ridersByHomeCity, homeCity ) ;
    }
    
    
    
    public LinkedList<IRider> getAllRiders() {
        return ridersById.inOrder() ;
    }
    
    
    
    public boolean removeRider(int riderId) {
        IRider rider = searchRiderById (riderId) ;
        
        if ( rider == null )
            return false ;
        
        LinkedList<IRide> rides = rider.getSchedule().inOrder() ;
        if ( !rides.empty() ) {
            rides.findFirst () ;
            while ( !rides.last() ) {
                leaveRide (rider, rides.retrieve() ) ;
                rides.findNext();
            }
            leaveRide (rider, rides.retrieve() ) ;
        }
        ridersById.removeKey(riderId);
        removeFromIndex (ridersByName, rider.getName(), riderId);
        removeFromIndex (ridersByHomeCity, rider.getHomeCity(), riderId);
        return true;    
    }

    
    
    public boolean addDriver ( IDriver driver ) {
        if ( driver == null || driversById.findKey(driver.getId()) || driversByPlate.findKey(driver.getVehiclePlate()) )
            return false ;

        driversById.insert ( driver.getId() , driver ) ;
        driversByPlate.insert ( driver.getVehiclePlate() , driver ) ;
        addToIndex ( driversByVehicleType , driver.getVehicleType() , driver.getId() , driver ) ;
        return true ;   
    }
    
    
    
    public IDriver searchDriverById ( int driverId ) {
        if ( driversById.findKey( driverId ) )
            return driversById.retrieve() ;
        return null ;
    }
    
    
    
    public LinkedList < IDriver > searchDriversByVehicleType ( VehicleType vehicleType ) {
        return listOf ( driversByVehicleType , vehicleType ) ;
    }
    
    
    
    public LinkedList < IDriver > getAllDrivers () {
        return driversById.inOrder () ;
    }
    
    
    
    public boolean removeDriver ( int driverId ) {
        IDriver driver = searchDriverById ( driverId ) ;
        
        if ( driver == null )
            return false ;
        
        LinkedList < IRide > rides = driver.getSchedule().inOrder() ;
        if ( !rides.empty() ) {
            rides.findFirst() ;
            while ( ! rides.last() ) {
                deleteRide ( rides.retrieve() ) ;
                rides.findNext() ; 
            }
            deleteRide ( rides.retrieve() ) ;
        }
        
        driversById.removeKey ( driverId ) ;
        driversByPlate.removeKey ( driver.getVehiclePlate() ) ;
        removeFromIndex ( driversByVehicleType , driver.getVehicleType() , driverId ) ;
        return true ;
    }
    
    
    
    public int schedulePrivateRide( String pickupLocation, String dropoffLocation, ITimeSlot timeSlot, int riderId, int driverId ) {
        IRider rider = searchRiderById ( riderId ) ;
        IDriver driver = searchDriverById ( driverId ) ;
        
        if ( timeSlot == null || rider == null || driver == null )
            return -1 ;
        
        if ( rider.getSchedule().findKey(timeSlot) || driver.getSchedule().findKey(timeSlot) )
            return -1 ;
        
        IRide ride = new PrivateRide ( nextRideId, pickupLocation, dropoffLocation, timeSlot, rider, driver ) ;
        nextRideId ++ ;
        rider.getSchedule().insert ( timeSlot, ride ) ;
        driver.getSchedule().insert ( timeSlot, ride ) ;
        addRideToIndexes ( ride ) ;
        return ride.getRideId () ;
    }
    
    
    
    public int scheduleSharedRide ( String pickupLocation, String dropoffLocation, ITimeSlot timeSlot, int[] riderIds, int driverId ) {
        if ( timeSlot == null || riderIds == null || riderIds.length < 2 )
            return -1 ;

        IDriver driver = searchDriverById( driverId ) ;

        if ( driver == null || driver.getSchedule().findKey(timeSlot) )
            return -1 ;

        SharedRide ride = new SharedRide( nextRideId, pickupLocation, dropoffLocation, timeSlot, driver ) ;
        IRider [] riders = new IRider [ riderIds.length ] ;
        for ( int i = 0 ; i < riderIds.length ; i++) {
            riders [i] = searchRiderById( riderIds[i] ) ;
            if ( riders[i] == null || riders[i].getSchedule().findKey(timeSlot) )
                return -1 ;
            if ( ! ride.addParticipant( riders[i] ) )
                return -1 ;
        }

        nextRideId++ ;
        for ( int i = 0 ; i < riders.length ; i++ )
            riders[i].getSchedule().insert( timeSlot, ride ) ;
        driver.getSchedule().insert( timeSlot, ride ) ;
        addRideToIndexes( ride ) ;
        return ride.getRideId() ;
    }
    
    
    
    public boolean cancelRide ( int rideId ) {
        if ( !ridesById.findKey(rideId) )
            return false ;
        deleteRide ( ridesById.retrieve() ) ;
        return true ;
    }
    

    
    public LinkedList < IRide > searchRidesByPickupLocation ( String pickupLocation ) {
        return listOf ( ridesByPickupLocation, pickupLocation ) ;
    }
    
    
    
    public LinkedList < IRide > searchRidesByRiderName ( String riderName ) {
        IBST < Integer, IRide > found = new BST < Integer, IRide > () ;
        LinkedList < IRider > riders = listOf ( ridersByName, riderName ) ;
        
        if ( ! riders.empty() ) {
            riders.findFirst() ;
            while ( ! riders.last() ) {
                addRides ( found, riders.retrieve() ) ;
                riders.findNext() ;
            }
            addRides ( found, riders.retrieve() ) ;
        }
        
        return found.inOrder() ;
    }
    
    
    
    private void addRides ( IBST < Integer, IRide > found, IPerson person ) {
        LinkedList <IRide> rides = person.getSchedule().inOrder() ;
        if ( rides.empty() )
            return ;
        rides.findFirst() ;
        while ( true ) {
            found.insert( rides.retrieve().getRideId(), rides.retrieve() ) ;
            if ( rides.last() )
                break ;
            rides.findNext () ;
        }
    }
    
    
    
    public LinkedList < IRider > getSharedRideParticipants ( int rideId ) {
        if ( ! ridesById.findKey( rideId ) )
            return new LinkedList < IRider > () ;
        IRide ride = ridesById.retrieve() ;
        if ( ! ( ride instanceof ISharedRide ) )
            return new LinkedList < IRider > () ;
        return ( ( ISharedRide ) ride ).getParticipants()  ;
    }
    
    
    
    public LinkedList < IRide > getAllRidesAlphabetically () {
        return joinRides ( ridesByPickupLocation.inOrder() ) ;
    }
    
    
    
    public LinkedList < IRide > searchRidesByPickupTimeRange ( IDateTime from, IDateTime to ) {
        return joinRides ( ridesByPickupTime.rangeSearch( from, to ) ) ;
    }

    
    
    public LinkedList < IDriver > findAvailableDrivers ( ITimeSlot timeSlot, VehicleType vehicleType ) {
        LinkedList < IDriver > result = new LinkedList < IDriver > () ;
        LinkedList < IDriver > drivers = listOf ( driversByVehicleType, vehicleType ) ;
        if ( drivers.empty() )
            return result ;
        drivers.findFirst() ;
        while ( ! drivers.last() ) {
            if ( ! drivers.retrieve().getSchedule().findKey( timeSlot ) )
                result.insert( drivers.retrieve() ) ;
            drivers.findNext() ;
        }
        if ( ! drivers.retrieve().getSchedule().findKey( timeSlot ) )
            result.insert( drivers.retrieve() ) ;
        return result ;
    }
    
    
    
    public int nbKeyCompRiderById ( int riderId ) {
        return ridersById.nbKeyComp(riderId) ;
    }

    
    
    public int indexSize ( IndexName index ) {
        switch ( index ) {
            
            case RIDERS_BY_ID:
                return ridersById.size() ;
                
            case RIDERS_BY_NAME:
                return ridersByName.size() ;
                
            case RIDERS_BY_HOME_CITY:
                return ridersByHomeCity.size() ;
                
            case DRIVERS_BY_ID:
                return driversById.size() ;
                
            case DRIVERS_BY_PLATE:
                return driversByPlate.size() ;
                
            case DRIVERS_BY_VEHICLE_TYPE:
                return driversByVehicleType.size() ;
                
            case RIDES_BY_ID:
                return ridesById.size() ;
                
            case RIDES_BY_PICKUP_LOCATION:
                return ridesByPickupLocation.size() ;
                
            case RIDES_BY_PICKUP_TIME:
                return ridesByPickupTime.size() ;
                
        }
        return -1;
    }

    
    
    public int indexHeight ( IndexName index ) {
        switch ( index ) {
            
            case RIDERS_BY_ID:
                return ridersById.height() ;
                
            case RIDERS_BY_NAME:
                return ridersByName.height() ;
                
            case RIDERS_BY_HOME_CITY:
                return ridersByHomeCity.height() ;
                
            case DRIVERS_BY_ID:
                return driversById.height() ;
                
            case DRIVERS_BY_PLATE:
                return driversByPlate.height() ;
                
            case DRIVERS_BY_VEHICLE_TYPE:
                return driversByVehicleType.height() ;
                
            case RIDES_BY_ID:
                return ridesById.height() ;
                
            case RIDES_BY_PICKUP_LOCATION:
                return ridesByPickupLocation.height() ;
                
            case RIDES_BY_PICKUP_TIME:
                return ridesByPickupTime.height() ;
        }
        return -1 ;
    }
    
    
    
    
    
    // Helper methods
    
    private void leaveRide ( IRider rider, IRide ride ) {
        if ( ride instanceof ISharedRide ) {
            ISharedRide shared = ( ISharedRide ) ride;
            shared.removeParticipantById( rider.getId() );
            rider.getSchedule().removeKey(ride.getTimeSlot());
            
            if ( ! shared.isEmpty() )
                return ;
            }
        
        deleteRide (ride);
       
    }
  

    
    private void addRideToIndexes ( IRide ride ) {
        ridesById.insert ( ride.getRideId(), ride ) ;
        addToIndex ( ridesByPickupTime, ride.getTimeSlot().getStart(), ride.getRideId(), ride ) ;
        addToIndex ( ridesByPickupLocation, ride.getPickupLocation(), ride.getRideId(), ride ) ;
    }
    
    
    
    private void deleteRide ( IRide ride ) {
        ITimeSlot slot = ride.getTimeSlot() ;
        ridesById.removeKey( ride.getRideId() ) ;
        removeFromIndex( ridesByPickupLocation, ride.getPickupLocation(), ride.getRideId() ) ;
        removeFromIndex( ridesByPickupTime, slot.getStart(), ride.getRideId() ) ;
        ride.getDriver().getSchedule().removeKey(slot) ;
        if ( ride instanceof IPrivateRide ) {
            IPrivateRide privateRide = ( IPrivateRide ) ride ;
            privateRide.getRider().getSchedule().removeKey(slot) ;
        } else {
            LinkedList < IRider > list = ( ( ISharedRide ) ride ).getParticipants() ;
            if ( list.empty() )
                return ;
            list.findFirst() ;
            while ( !list.last() ) {
                list.retrieve().getSchedule().removeKey(slot) ;
                list.findNext() ;
            }
            list.retrieve().getSchedule().removeKey(slot) ;
        }
    }
    
    
    
    private LinkedList < IRide > joinRides ( LinkedList < IBST < Integer, IRide > > inners ) {
        LinkedList < IRide > result = new LinkedList < IRide > () ;
        if ( inners.empty() )
            return result ;
        inners.findFirst () ;
        while ( ! inners.last () ) {
            addAll ( result, inners.retrieve().inOrder() ) ;
            inners.findNext() ;
        }
        
        addAll ( result, inners.retrieve().inOrder() ) ;
        return result ;
    }
    
    
    
    private void addAll ( LinkedList < IRide > to , LinkedList < IRide > from ) {
        if ( from.empty() )
            return ;
        from.findFirst() ;
        while ( ! from.last() ) {
            to.insert( from.retrieve() ) ;
            from.findNext() ;
        }
        to.insert ( from.retrieve() ) ; 
    }
    
    
    
    private <K extends Comparable<K>, T> void addToIndex(IBST<K, IBST<Integer, T>> index, K key, int id, T obj) {
        if ( index.findKey(key))
            index.retrieve().insert(id, obj);
        else {
            IBST <Integer, T> inner = new BST <Integer, T> ();
            inner.insert(id, obj);
            index.insert(key, inner);
        }
    }
    
    
    
    private <K extends Comparable<K>, T> void removeFromIndex(IBST<K, IBST<Integer, T>> index, K key, int id) {
        if ( ! index.findKey ( key ))
            return ;
        
            IBST <Integer, T> inner = index.retrieve() ;
            inner.removeKey ( id ) ;
            
            if ( inner.empty() )
                index.removeKey( key ) ;
    }
    
    
    
    private <K extends Comparable<K>, T> LinkedList<T> listOf(IBST<K, IBST<Integer, T>> index, K key) {
        if ( ! index.findKey( key ) )
            return new LinkedList <T> () ;
        return index.retrieve().inOrder() ;
    }
    
    
    
    
    // Bonus helper method
    private <T> IBST<Integer, T> balance(IBST<Integer, T> tree) {
        int n = tree.size();

        // 1. Copy the records into an array, sorted by ID.
        Object[] a = new Object[n];
        LinkedList<T> list = tree.inOrder();
        if (!list.empty()) {
            list.findFirst();
            for (int i = 0; i < n; i++) {
                a[i] = list.retrieve();
                if (!list.last())
                    list.findNext();
            }
        }

        // 2. Insert middle-first into a new tree.
        IBST<Integer, T> result = new BST<Integer, T>();
        int[] lo = new int[n + 1], hi = new int[n + 1];
        lo[0] = 0;
        hi[0] = n - 1;
        int top = 1;
        while (top > 0) {
            top--;
            int l = lo[top], h = hi[top];
            if (l > h)
                continue;
            int mid = (l + h) / 2;
            T x = (T) a[mid];
            int key = (x instanceof IPerson) ? ((IPerson) x).getId() : ((IRide) x).getRideId();
            result.insert(key, x);
            lo[top] = mid + 1;  
            hi[top] = h;        
            top++;   // right half (done second)
            lo[top] = l;        
            hi[top] = mid - 1;  
            top++;   // left half (done first)
        }
        return result;
    }
    
}