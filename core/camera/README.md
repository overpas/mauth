# core:camera

Holds the live platform camera that reads QR codes, and the request for camera access. It gives the
text of the codes that it reads and decides nothing about that text. A target without a camera
reports a camera error and a denied access. The picture stays in memory: the module records, keeps
and sends nothing.
