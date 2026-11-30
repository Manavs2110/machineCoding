package mainLLDproblems.chessGame;


import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

enum Color{
    WHITE, BLACK
}
enum PieceType{
    ROOK, PAWN, KING, QUEEN, KNIGHT, BISHOP
}
enum Status{
    ACTIVE, CHECK, CHECKMATE, STALEMATE
}
enum MoveType{
    NORMAL, EN_PASANT, DOUBLE_PAWN, CASTLING, PROMOTION
}
class Player{
    String name;
    Color color;
    Player(String name, Color color) { this.name = name; this.color = color; }
}
class Cell{
    int row, col;
    Piece piece;
    Cell(int row, int col) { this.row = row; this.col = col; }
}

// WHITE starts at rows 6-7 (moves up, row decreases), BLACK at rows 0-1 (moves down)
class Board{
    Cell[][] cells = new Cell[8][8];

    Board(){
        for(int r = 0; r < 8; r++)
            for(int c = 0; c < 8; c++)
                cells[r][c] = new Cell(r, c);
        for(int c = 0; c < 8; c++){
            cells[1][c].piece = new Pawn(Color.BLACK);
            cells[6][c].piece = new Pawn(Color.WHITE);
        }
        placeBackRank(0, Color.BLACK);
        placeBackRank(7, Color.WHITE);
    }

    private void placeBackRank(int row, Color color){
        cells[row][0].piece = new Rook(color);
        cells[row][1].piece = new Knight(color);
        cells[row][2].piece = new Bishop(color);
        cells[row][3].piece = new Queen(color);
        cells[row][4].piece = new King(color);
        cells[row][5].piece = new Bishop(color);
        cells[row][6].piece = new Knight(color);
        cells[row][7].piece = new Rook(color);
    }

    Cell getCell(int row, int column){
        return cells[row][column];
    }

    boolean inBounds(int row, int column){
        return row >= 0 && row < 8 && column >= 0 && column < 8;
    }
}

class Move{
    Cell from;
    Cell to;
    MoveType moveType;
    Move(Cell from, Cell to, MoveType moveType) {
        this.from = from;
        this.to = to;
        this.moveType = moveType;
    }
}

abstract class Piece{
    static final int[][] STRAIGHT = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
    static final int[][] DIAGONAL = {{1, 1}, {1, -1}, {-1, 1}, {-1, -1}};

    Color color;
    PieceType pieceType;
    boolean hasMoved;

    Piece(Color color, PieceType pieceType){
        this.color = color;
        this.pieceType = pieceType;
    }

    // pseudo-legal moves: movement rules only.
    // Game filters out the moves that leave own king in check.
    abstract List<Move> getAllMoves(Board board, Cell from);

    // walk in each direction until blocked (rook, bishop, queen)
    List<Move> slide(Board board, Cell from, int[][] dirs){
        List<Move> moves = new ArrayList<>();
        for(int[] d : dirs){
            int r = from.row + d[0], c = from.col + d[1];
            while(board.inBounds(r, c)){
                Cell to = board.getCell(r, c);
                if(to.piece == null){
                    moves.add(new Move(from, to, MoveType.NORMAL));
                } else {
                    if(to.piece.color != color) moves.add(new Move(from, to, MoveType.NORMAL));
                    break;
                }
                r += d[0];
                c += d[1];
            }
        }
        return moves;
    }

    // one step to each offset (king, knight)
    List<Move> step(Board board, Cell from, int[][] offsets){
        List<Move> moves = new ArrayList<>();
        for(int[] o : offsets){
            int r = from.row + o[0], c = from.col + o[1];
            if(!board.inBounds(r, c)) continue;
            Cell to = board.getCell(r, c);
            if(to.piece == null || to.piece.color != color) moves.add(new Move(from, to, MoveType.NORMAL));
        }
        return moves;
    }
}

class Rook extends Piece {
    Rook(Color color) { super(color, PieceType.ROOK); }

    @Override
    List<Move> getAllMoves(Board board, Cell from) {
        return slide(board, from, STRAIGHT);
    }
}

class Bishop extends Piece {
    Bishop(Color color) { super(color, PieceType.BISHOP); }

    @Override
    List<Move> getAllMoves(Board board, Cell from) {
        return slide(board, from, DIAGONAL);
    }
}

class Queen extends Piece {
    Queen(Color color) { super(color, PieceType.QUEEN); }

    @Override
    List<Move> getAllMoves(Board board, Cell from) {
        List<Move> moves = slide(board, from, STRAIGHT);
        moves.addAll(slide(board, from, DIAGONAL));
        return moves;
    }
}

class Knight extends Piece {
    static final int[][] OFFSETS = {{2, 1}, {2, -1}, {-2, 1}, {-2, -1}, {1, 2}, {1, -2}, {-1, 2}, {-1, -2}};

    Knight(Color color) { super(color, PieceType.KNIGHT); }

    @Override
    List<Move> getAllMoves(Board board, Cell from) {
        return step(board, from, OFFSETS);
    }
}

class Pawn extends Piece {
    Pawn(Color color) { super(color, PieceType.PAWN); }

    @Override
    List<Move> getAllMoves(Board board, Cell from) {
        List<Move> moves = new ArrayList<>();
        int dir = color == Color.WHITE ? -1 : 1;
        int lastRow = color == Color.WHITE ? 0 : 7;
        int r = from.row + dir;

        // forward one, and two from the start
        Cell one = board.getCell(r, from.col);
        if(one.piece == null){
            moves.add(new Move(from, one, r == lastRow ? MoveType.PROMOTION : MoveType.NORMAL));
            Cell two = board.getCell(r + dir, from.col);
            if(!hasMoved && two.piece == null) moves.add(new Move(from, two, MoveType.DOUBLE_PAWN));
        }

        // diagonal captures
        for(int dc : new int[]{-1, 1}){
            int c = from.col + dc;
            if(!board.inBounds(r, c)) continue;
            Cell to = board.getCell(r, c);
            if(to.piece != null && to.piece.color != color)
                moves.add(new Move(from, to, r == lastRow ? MoveType.PROMOTION : MoveType.NORMAL));
        }
        // TODO: en passant (needs the last move from gameLog)
        return moves;
    }
}

class King extends Piece {
    King(Color color) { super(color, PieceType.KING); }

    @Override
    List<Move> getAllMoves(Board board, Cell from) {
        List<Move> moves = step(board, from, STRAIGHT);
        moves.addAll(step(board, from, DIAGONAL));
        moves.addAll(addCastling(board, from));
        return moves;
    }

    // only checks rook/king unmoved and empty cells in between.
    // "not in check / not through check" is verified in Game.
    private List<Move> addCastling(Board board, Cell from){
        List<Move> moves = new ArrayList<>();
        if(hasMoved) return moves;
        // king side
        Cell kingSideCell = board.getCell(from.row, 7);
        Piece kingSide = kingSideCell.piece;
        if(kingSide != null && kingSide.pieceType == PieceType.ROOK && !kingSide.hasMoved && checkInbetween(board, from, kingSideCell)) {
            moves.add(new Move(from, board.getCell(from.row, from.col+2), MoveType.CASTLING));
        }

        // queen side
        Cell queenSideCell = board.getCell(from.row, 0);
        Piece queenSide = queenSideCell.piece;
        if(queenSide != null && queenSide.pieceType == PieceType.ROOK && !queenSide.hasMoved && checkInbetween(board, from, queenSideCell)) {
            moves.add(new Move(from, board.getCell(from.row, from.col-2), MoveType.CASTLING));
        }
        return moves;
    }
    // all cells strictly between king and rook must be empty
    private boolean checkInbetween(Board board, Cell king, Cell rook){
        for(int c = Math.min(king.col, rook.col) + 1; c < Math.max(king.col, rook.col); c++){
            if(board.getCell(king.row, c).piece != null) return false;
        }
        return true;
    }
}

class Game{
    Board board = new Board();
    // player1 is always WHITE, player2 is always BLACK
    private Player player1;
    private Player player2;
    private boolean isWhiteTurn = true;
    private List<Move> gameLog = new ArrayList<>();
    Status status = Status.ACTIVE;

    Game(Player player1, Player player2){
        this.player1 = player1;
        this.player2 = player2;
    }

    boolean isOver(){
        return status == Status.CHECKMATE || status == Status.STALEMATE;
    }

    void start(){
        Scanner sc = new Scanner(System.in);
        while(!isOver()){
            Player current = isWhiteTurn ? player1 : player2;
            System.out.println(current.name + " (" + status + "), enter fromRow fromCol toRow toCol:");
            Cell from = board.getCell(sc.nextInt(), sc.nextInt());
            Cell to = board.getCell(sc.nextInt(), sc.nextInt());
            if(!makeMove(from, to, current)) System.out.println("Invalid move");
        }
        System.out.println("Game over: " + status);
    }

    boolean makeMove(Cell from, Cell to, Player player){
        if(isOver()) return false;
        // must be this player's turn and this player's piece
        if(player.color != (isWhiteTurn ? Color.WHITE : Color.BLACK)) return false;
        Piece piece = from.piece;
        if(piece == null || piece.color != player.color) return false;

        // the move must be one of the piece's legal moves
        Move move = null;
        for(Move m : getLegalMoves(from)){
            if(m.to == to) { move = m; break; }
        }
        if(move == null) return false;

        applyMove(move);
        gameLog.add(move);
        isWhiteTurn = !isWhiteTurn;
        updateStatus();
        return true;
    }

    // pseudo-legal moves minus the ones that expose own king
    List<Move> getLegalMoves(Cell from){
        List<Move> legal = new ArrayList<>();
        Piece piece = from.piece;
        for(Move m : piece.getAllMoves(board, from)){
            if(m.moveType == MoveType.CASTLING && !castlingSafe(m)) continue;
            if(leavesKingInCheck(m, piece.color)) continue;
            legal.add(m);
        }
        return legal;
    }

    // king must not castle out of, through, or into check
    private boolean castlingSafe(Move m){
        Color color = m.from.piece.color;
        Cell mid = board.getCell(m.from.row, (m.from.col + m.to.col) / 2);
        return !isUnderAttack(m.from, color) && !isUnderAttack(mid, color) && !isUnderAttack(m.to, color);
    }

    // try the move, look at own king, put everything back
    private boolean leavesKingInCheck(Move move, Color color){
        Piece moved = move.from.piece;
        Piece captured = move.to.piece;
        move.to.piece = moved;
        move.from.piece = null;
        boolean inCheck = isKingInCheck(color);
        move.from.piece = moved;
        move.to.piece = captured;
        return inCheck;
    }

    boolean isKingInCheck(Color color){
        for(int r = 0; r < 8; r++){
            for(int c = 0; c < 8; c++){
                Piece p = board.getCell(r, c).piece;
                if(p != null && p.color == color && p.pieceType == PieceType.KING)
                    return isUnderAttack(board.getCell(r, c), color);
            }
        }
        return false;
    }

    // is this cell attacked by any piece of the opposite color of "color"
    private boolean isUnderAttack(Cell cell, Color color){
        for(int r = 0; r < 8; r++){
            for(int c = 0; c < 8; c++){
                Cell from = board.getCell(r, c);
                Piece p = from.piece;
                if(p == null || p.color == color) continue;
                if(p.pieceType == PieceType.PAWN){
                    // pawns attack diagonally, not where they move
                    int dir = p.color == Color.WHITE ? -1 : 1;
                    if(cell.row == r + dir && Math.abs(cell.col - c) == 1) return true;
                    continue;
                }
                for(Move m : p.getAllMoves(board, from)){
                    if(m.to == cell && m.moveType != MoveType.CASTLING) return true;
                }
            }
        }
        return false;
    }

    private boolean hasAnyLegalMove(Color color){
        for(int r = 0; r < 8; r++){
            for(int c = 0; c < 8; c++){
                Cell from = board.getCell(r, c);
                if(from.piece != null && from.piece.color == color && !getLegalMoves(from).isEmpty())
                    return true;
            }
        }
        return false;
    }

    // after a move, look at the player who has to move next
    private void updateStatus(){
        Color next = isWhiteTurn ? Color.WHITE : Color.BLACK;
        boolean inCheck = isKingInCheck(next);
        if(!hasAnyLegalMove(next)) status = inCheck ? Status.CHECKMATE : Status.STALEMATE;
        else status = inCheck ? Status.CHECK : Status.ACTIVE;
    }

    private void applyMove(Move move){
        Cell from = move.from;
        Cell to = move.to;
        if(move.moveType == MoveType.CASTLING){
            // king side: rook from col 7 to just left of king, queen side: col 0 to just right of king
            boolean kingSide = to.col > from.col;
            Cell rookFrom = board.getCell(from.row, kingSide ? 7 : 0);
            Cell rookTo = board.getCell(from.row, kingSide ? to.col - 1 : to.col + 1);
            movePiece(rookFrom, rookTo);
        }
        movePiece(from, to);   // normal move, and the king's part of castling
        if(move.moveType == MoveType.PROMOTION) to.piece = new Queen(to.piece.color);   // always queen for now
    }

    private void movePiece(Cell from, Cell to){
        to.piece = from.piece;
        from.piece = null;
        to.piece.hasMoved = true;
    }
}

public class Main {

    static boolean move(Game g, Player p, int fr, int fc, int tr, int tc){
        return g.makeMove(g.board.getCell(fr, fc), g.board.getCell(tr, tc), p);
    }

    public static void main(String[] args){
        Player w = new Player("White", Color.WHITE);
        Player b = new Player("Black", Color.BLACK);

        // castling not allowed from the start position, wrong turn not allowed
        Game g1 = new Game(w, b);
        System.out.println("castle at start: " + move(g1, w, 7, 4, 7, 6));
        System.out.println("black moves first: " + move(g1, b, 1, 4, 3, 4));
        move(g1, w, 6, 4, 4, 4);
        move(g1, b, 1, 4, 3, 4);
        move(g1, w, 7, 6, 5, 5);
        move(g1, b, 0, 1, 2, 2);
        move(g1, w, 7, 5, 4, 2);
        move(g1, b, 1, 0, 2, 0);
        System.out.println("castle king side: " + move(g1, w, 7, 4, 7, 6));
        System.out.println("king on g1: " + g1.board.getCell(7, 6).piece.pieceType
                + ", rook on f1: " + g1.board.getCell(7, 5).piece.pieceType);

        // fool's mate
        Game g2 = new Game(w, b);
        move(g2, w, 6, 5, 5, 5);
        move(g2, b, 1, 4, 3, 4);
        move(g2, w, 6, 6, 4, 6);
        move(g2, b, 0, 3, 4, 7);
        System.out.println("fool's mate status: " + g2.status);
        System.out.println("move after mate: " + move(g2, w, 6, 0, 5, 0));
    }
}
