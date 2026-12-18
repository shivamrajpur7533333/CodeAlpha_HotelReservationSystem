import java.util.*;
import java.nio.file.*;
import java.io.*;
import java.time.*;
public class HotelReservationSystem {
    static class Room {int number,rate;String type;Room(int n,String t,int r){number=n;type=t;rate=r;}}
    static class Booking implements Serializable {private static final long serialVersionUID=1L;String id,guest;int room;LocalDate start,end;long total;Booking(String g,int r,LocalDate s,LocalDate e,long t){id=UUID.randomUUID().toString();guest=g;room=r;start=s;end=e;total=t;}public String toString(){return id+" | "+guest+" | Room "+room+" | "+start+" to "+end+" | INR "+total+" | Simulated paid";}}
    static final Path FILE=Paths.get("bookings.dat");
    static boolean available(int room,LocalDate start,LocalDate end,List<Booking> bookings){for(Booking b:bookings)if(b.room==room&&start.isBefore(b.end)&&end.isAfter(b.start))return false;return true;}
    static void save(List<Booking> bookings)throws IOException{Path tmp=Paths.get("bookings.tmp");try(ObjectOutputStream out=new ObjectOutputStream(Files.newOutputStream(tmp))){out.writeObject(bookings);}Files.move(tmp,FILE,StandardCopyOption.REPLACE_EXISTING);}
    public static void main(String[] args){
        List<Booking> bookings=new ArrayList<>();
        if(Files.exists(FILE)){try(ObjectInputStream in=new ObjectInputStream(Files.newInputStream(FILE))){Object data=in.readObject();for(Object b:(List<?>)data)bookings.add((Booking)b);}catch(Exception e){System.out.println("Cannot read booking file; exiting to protect data.");return;}}
        Room[] rooms={new Room(101,"Standard",1500),new Room(102,"Standard",1500),new Room(201,"Deluxe",2500),new Room(301,"Suite",4000)};Scanner sc=new Scanner(System.in);
        while(true){System.out.println("\n1. Search rooms  2. Book room  3. Cancel  4. Booking details  5. Exit");String c=sc.nextLine().trim();if(c.equals("5"))break;
            try{
                if(c.equals("1")||c.equals("2")){
                    System.out.print("Check-in (YYYY-MM-DD): ");LocalDate start=LocalDate.parse(sc.nextLine());System.out.print("Check-out (YYYY-MM-DD): ");LocalDate end=LocalDate.parse(sc.nextLine());
                    if(start.isBefore(LocalDate.now())||!end.isAfter(start)){System.out.println("Invalid dates.");continue;}
                    for(Room r:rooms)if(available(r.number,start,end,bookings))System.out.println(r.number+" "+r.type+" INR "+r.rate+"/night");
                    if(c.equals("1"))continue;
                    System.out.print("Room number: ");int n=Integer.parseInt(sc.nextLine());Room selected=null;for(Room r:rooms)if(r.number==n)selected=r;
                    if(selected==null||!available(n,start,end,bookings)){System.out.println("Room unavailable.");continue;}
                    System.out.print("Guest name: ");String guest=sc.nextLine().trim();if(guest.isEmpty())continue;
                    long total=java.time.temporal.ChronoUnit.DAYS.between(start,end)*selected.rate;System.out.println("Total INR "+total+". Confirm simulated payment (yes/no)?");if(!sc.nextLine().equalsIgnoreCase("yes"))continue;
                    Booking b=new Booking(guest,n,start,end,total);List<Booking> next=new ArrayList<>(bookings);next.add(b);save(next);bookings=next;System.out.println("Confirmed: "+b);
                }else if(c.equals("3")){System.out.print("Booking ID: ");String id=sc.nextLine().trim();List<Booking> next=new ArrayList<>(bookings);boolean removed=next.removeIf(b->b.id.equals(id));if(removed){save(next);bookings=next;System.out.println("Cancelled; simulated refund recorded by cancellation.");}else System.out.println("Booking not found.");}
                else if(c.equals("4")){if(bookings.isEmpty())System.out.println("No bookings.");for(Booking b:bookings)System.out.println(b);}
                else System.out.println("Invalid choice.");
            }catch(IOException e){System.out.println("Save failed; booking unchanged.");}catch(RuntimeException e){System.out.println("Invalid input.");}
        }
    }
}
