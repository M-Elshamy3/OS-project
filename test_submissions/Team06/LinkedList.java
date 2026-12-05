public class LinkedList {

    private  Node   head ;

    private static class  Node {
        int   val ;
        Node  nxt ;
        Node( int   val ) {
            this.val = val ;
            this.nxt = null ;
        }
    }

    public void  addFirst( int   val ) {
        Node  nn  =  new  Node( val ) ;
        nn.nxt  =  head ;
        head  =  nn ;
    }

    public void  addLast( int   val ) {
        Node  nn  =  new  Node( val ) ;
        if ( head  ==  null ) {
            head  =  nn ;
            return ;
        }
        Node  cur  =  head ;
        while ( cur.nxt  !=  null ) {
            cur  =  cur.nxt ;
        }
        cur.nxt  =  nn ;
    }

    public boolean  remove( int   val ) {
        if ( head  ==  null )  return  false ;
        if ( head.val  ==  val ) {
            head  =  head.nxt ;
            return  true ;
        }
        Node  cur  =  head ;
        while ( cur.nxt  !=  null ) {
            if ( cur.nxt.val  ==  val ) {
                cur.nxt  =  cur.nxt.nxt ;
                return  true ;
            }
            cur  =  cur.nxt ;
        }
        return  false ;
    }

    public boolean  has( int   val ) {
        Node  cur  =  head ;
        while ( cur  !=  null ) {
            if ( cur.val  ==  val )  return  true ;
            cur  =  cur.nxt ;
        }
        return  false ;
    }

    public void  show() {
        Node  cur  =  head ;
        while ( cur  !=  null ) {
            System.out.print( cur.val  +  " -> " ) ;
            cur  =  cur.nxt ;
        }
        System.out.println( "null" ) ;
    }

    public int  length() {
        int  cnt  =  0 ;
        Node  cur  =  head ;
        while ( cur  !=  null ) {
            cnt++ ;
            cur  =  cur.nxt ;
        }
        return  cnt ;
    }

    public static void main( String[]  args ) {
        LinkedList  ll  =  new  LinkedList() ;
        ll.addLast( 10 ) ;
        ll.addLast( 20 ) ;
        ll.addLast( 30 ) ;
        ll.addFirst( 5 ) ;
        ll.show() ;
        ll.remove( 20 ) ;
        ll.show() ;
        System.out.println( "Contains 10: "  +  ll.has( 10 ) ) ;
        System.out.println( "Size: "  +  ll.length() ) ;
    }
}
